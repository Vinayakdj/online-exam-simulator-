package com.efe.examSimulator.exam.submission.submit.service;

import com.efe.examSimulator.exam.submission.submit.dto.VExamResultDto;
import com.efe.examSimulator.exam.submission.submit.dto.VSectionScoreDto;
import com.efe.examSimulator.exam.submission.submit.entity.VCandidateAnswer;
import com.efe.examSimulator.exam.submission.submit.entity.VCandidateExam;
import com.efe.examSimulator.exam.submission.submit.entity.VCandidateExamQuestion;
import com.efe.examSimulator.exam.submission.submit.entity.VExamResult;
import com.efe.examSimulator.exam.submission.submit.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service implementation for calculating and managing exam results
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VExamResultCalculationServiceImpl implements VExamResultCalculationService {

    private final VCandidateExamRepository candidateExamRepository;
    private final VCandidateAnswerRepository candidateAnswerRepository;
    private final VQuestionRepository questionRepository;
    private final VCandidateExamQuestionRepository candidateExamQuestionRepository;
    private final VExamResultRepository examResultRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Default passing percentage (can be made configurable)
    private static final double DEFAULT_PASSING_PERCENTAGE = 60.0;

    @Override
    @Transactional
    public VExamResultDto calculateExamResult(Integer candidateExamId) {
        log.info("Calculating exam result for candidateExamId: {}", candidateExamId);

        // Get candidate exam details
        VCandidateExam candidateExam = candidateExamRepository.findById(candidateExamId)
                .orElseThrow(() -> new RuntimeException("Candidate exam not found: " + candidateExamId));

        // Calculate section scores
        List<VSectionScoreDto> sectionScores = calculateSectionScores(candidateExamId);

        // Calculate totals
        Integer totalObtainedMarks = calculateTotalObtainedMarks(candidateExamId);
        Integer totalMaxMarks = calculateTotalMaxMarks(candidateExamId);

        // Calculate question statistics
        int[] questionStats = calculateQuestionStatistics(candidateExamId);
        int totalQuestions = questionStats[0];
        int questionsAttempted = questionStats[1];
        int correctAnswers = questionStats[2];
        int incorrectAnswers = questionStats[3];

        // Determine pass status
        boolean passed = determinePassStatus(candidateExamId, totalObtainedMarks, totalMaxMarks);
        Integer passingMarks = getPassingMarks(candidateExam.getExamId());

        // Build result DTO
        VExamResultDto resultDto = VExamResultDto.builder()
                .candidateExamId(candidateExamId)
                .candidateId(candidateExam.getCandidateId())
                .examId(candidateExam.getExamId())
                .totalObtainedMarks(totalObtainedMarks)
                .totalMaxMarks(totalMaxMarks)
                .overallPercentage(totalMaxMarks > 0 ? (totalObtainedMarks * 100.0) / totalMaxMarks : 0.0)
                .passed(passed)
                .passingMarks(passingMarks)
                .totalQuestions(totalQuestions)
                .questionsAttempted(questionsAttempted)
                .correctAnswers(correctAnswers)
                .incorrectAnswers(incorrectAnswers)
                .unansweredQuestions(totalQuestions - questionsAttempted)
                .sectionScores(sectionScores)
                .examStartTime(candidateExam.getStartTime())
                .examEndTime(candidateExam.getEndTime())
                .resultCalculatedAt(LocalDateTime.now())
                .resultStatus(passed ? "PASS" : "FAIL")
                .remarks(generateRemarks(passed, totalObtainedMarks, totalMaxMarks))
                .build();

        log.info("Calculated exam result for candidateExamId: {} - Score: {}/{} ({}%), Status: {}",
                candidateExamId, totalObtainedMarks, totalMaxMarks,
                String.format("%.2f", resultDto.getOverallPercentage()), resultDto.getResultStatus());

        return resultDto;
    }

    @Override
    public List<VSectionScoreDto> calculateSectionScores(Integer candidateExamId) {
        log.debug("Calculating section scores for candidateExamId: {}", candidateExamId);

        // Get all candidate answers with marks
        List<VCandidateAnswer> candidateAnswers = candidateAnswerRepository.findByCandidateExamId(candidateExamId);

        // Get section-wise total marks from questions
        List<Object[]> sectionTotalMarks = questionRepository.getTotalMarksBySectionForCandidateExam(candidateExamId);

        // Get all candidate exam questions to map question IDs to sections
        List<VCandidateExamQuestion> candidateExamQuestions = candidateExamQuestionRepository
                .findByCandidateExamId(candidateExamId);

        Map<Integer, Integer> questionToSectionMap = candidateExamQuestions.stream()
                .collect(Collectors.toMap(
                        VCandidateExamQuestion::getQuestionId,
                        VCandidateExamQuestion::getSectionId,
                        (existing, replacement) -> existing // Handle duplicates by keeping first
                ));

        // Group answers by section
        Map<Integer, List<VCandidateAnswer>> answersBySection = candidateAnswers.stream()
                .collect(Collectors.groupingBy(answer ->
                        questionToSectionMap.getOrDefault(answer.getQuestionId(), 0)
                ));

        // Calculate scores for each section
        Map<Integer, VSectionScoreDto> sectionScoreMap = new HashMap<>();

        // Initialize with total marks from questions
        for (Object[] sectionData : sectionTotalMarks) {
            Integer sectionId = (Integer) sectionData[0];
            Long totalMarks = (Long) sectionData[1];

            sectionScoreMap.put(sectionId, new VSectionScoreDto(
                    sectionId, 0, totalMarks.intValue()));
        }

        // Calculate obtained marks and question counts
        for (Map.Entry<Integer, List<VCandidateAnswer>> entry : answersBySection.entrySet()) {
            Integer sectionId = entry.getKey();
            List<VCandidateAnswer> answers = entry.getValue();

            int obtainedMarks = answers.stream()
                    .mapToInt(answer -> answer.getMarks() != null ? answer.getMarks() : 0)
                    .sum();

            int questionsAttempted = answers.size();

            // Get total questions for this section
            Long totalQuestions = candidateExamQuestions.stream()
                    .filter(ceq -> ceq.getSectionId().equals(sectionId))
                    .count();

            VSectionScoreDto sectionScore = sectionScoreMap.get(sectionId);
            if (sectionScore != null) {
                sectionScore.setObtainedMarks(obtainedMarks);
                sectionScore.setQuestionsAttempted(questionsAttempted);
                sectionScore.setTotalQuestions(totalQuestions.intValue());
            }
        }

        return new ArrayList<>(sectionScoreMap.values());
    }

    @Override
    public Integer calculateTotalObtainedMarks(Integer candidateExamId) {
        return candidateAnswerRepository.calculateTotalScore(candidateExamId);
    }

    @Override
    public Integer calculateTotalMaxMarks(Integer candidateExamId) {
        return questionRepository.getTotalMarksByCandidateExamId(candidateExamId);
    }

    @Override
    public boolean determinePassStatus(Integer candidateExamId, Integer obtainedMarks, Integer totalMarks) {
        if (totalMarks == null || totalMarks == 0) {
            return false;
        }

        double percentage = (obtainedMarks * 100.0) / totalMarks;
        return percentage >= DEFAULT_PASSING_PERCENTAGE;
    }

    @Override
    @Transactional
    public VExamResult saveExamResult(VExamResultDto examResultDto) {
        log.info("Saving exam result for candidateExamId: {}", examResultDto.getCandidateExamId());

        // Check if result already exists
        Optional<VExamResult> existingResult = examResultRepository.findByCandidateExamId(
                examResultDto.getCandidateExamId());

        VExamResult examResult;
        if (existingResult.isPresent()) {
            examResult = existingResult.get();
            log.info("Updating existing exam result for candidateExamId: {}", examResultDto.getCandidateExamId());
        } else {
            examResult = new VExamResult();
            examResult.setCandidateExamId(examResultDto.getCandidateExamId());
        }

        // Set result data
        examResult.setTotalScore(examResultDto.getTotalObtainedMarks());
        examResult.setSectionScores(convertSectionScoresToJson(examResultDto.getSectionScores()));
        examResult.setPassed(examResultDto.getPassed());
        examResult.setResultDate(examResultDto.getResultCalculatedAt());

        VExamResult savedResult = examResultRepository.save(examResult);
        log.info("Successfully saved exam result with ID: {} for candidateExamId: {}",
                savedResult.getResultId(), examResultDto.getCandidateExamId());

        return savedResult;
    }

    @Override
    public Integer getPassingMarks(Integer examId) {
        // This is a basic implementation. In a real system, this would fetch from exam configuration
        Integer totalMarks = questionRepository.getTotalMarksByCandidateExamId(examId);
        if (totalMarks != null) {
            return (int) Math.ceil(totalMarks * DEFAULT_PASSING_PERCENTAGE / 100.0);
        }
        return 0;
    }

    @Override
    public String convertSectionScoresToJson(List<VSectionScoreDto> sectionScores) {
        try {
            return objectMapper.writeValueAsString(sectionScores);
        } catch (JsonProcessingException e) {
            log.error("Error converting section scores to JSON", e);
            return "[]";
        }
    }

    @Override
    public List<VSectionScoreDto> parseSectionScoresFromJson(String sectionScoresJson) {
        try {
            if (sectionScoresJson == null || sectionScoresJson.trim().isEmpty()) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(sectionScoresJson, new TypeReference<List<VSectionScoreDto>>() {});
        } catch (JsonProcessingException e) {
            log.error("Error parsing section scores from JSON", e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public VExamResultDto processAndSaveExamResult(Integer candidateExamId) {
        log.info("Processing and saving exam result for candidateExamId: {}", candidateExamId);

        // Calculate result
        VExamResultDto resultDto = calculateExamResult(candidateExamId);

        // Save to database
        saveExamResult(resultDto);

        return resultDto;
    }

    @Override
    public VExamResultDto getExistingExamResult(Integer candidateExamId) {
        Optional<VExamResult> existingResult = examResultRepository.findByCandidateExamId(candidateExamId);

        if (existingResult.isPresent()) {
            VExamResult result = existingResult.get();

            // Convert to DTO (basic conversion)
            return VExamResultDto.builder()
                    .resultId(result.getResultId())
                    .candidateExamId(result.getCandidateExamId())
                    .totalObtainedMarks(result.getTotalScore())
                    .passed(result.getPassed())
                    .sectionScores(parseSectionScoresFromJson(result.getSectionScores()))
                    .resultCalculatedAt(result.getResultDate())
                    .build();
        }

        return null;
    }

    @Override
    public int[] calculateQuestionStatistics(Integer candidateExamId) {
        // Get total questions assigned
        Long totalQuestionsCount = candidateExamQuestionRepository.countQuestionsByCandidateExamId(candidateExamId);
        int totalQuestions = totalQuestionsCount.intValue();

        // Get all candidate answers
        List<VCandidateAnswer> answers = candidateAnswerRepository.findByCandidateExamId(candidateExamId);

        int questionsAttempted = answers.size();
        int correctAnswers = (int) answers.stream()
                .filter(answer -> answer.getIsCorrect() != null && answer.getIsCorrect())
                .count();
        int incorrectAnswers = questionsAttempted - correctAnswers;

        return new int[]{totalQuestions, questionsAttempted, correctAnswers, incorrectAnswers};
    }

    /**
     * Generate remarks based on performance
     */
    private String generateRemarks(boolean passed, Integer obtainedMarks, Integer totalMarks) {
        if (totalMarks == null || totalMarks == 0) {
            return "No questions attempted";
        }

        double percentage = (obtainedMarks * 100.0) / totalMarks;

        if (passed) {
            if (percentage >= 90) {
                return "Excellent performance";
            } else if (percentage >= 80) {
                return "Very good performance";
            } else {
                return "Good performance";
            }
        } else {
            return "Needs improvement";
        }
    }
}