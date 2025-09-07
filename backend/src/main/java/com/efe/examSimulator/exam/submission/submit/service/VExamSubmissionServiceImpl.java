package com.efe.examSimulator.exam.submission.submit.service;

import com.efe.examSimulator.exam.submission.submit.dto.VExamResultDto;
import com.efe.examSimulator.exam.submission.submit.dto.VExamSubmissionRequestDto;
import com.efe.examSimulator.exam.submission.submit.dto.VExamSubmissionResponseDto;
import com.efe.examSimulator.exam.submission.submit.dto.VQuestionAnswerDto;
import com.efe.examSimulator.exam.submission.submit.entity.VCandidateAnswer;
import com.efe.examSimulator.exam.submission.submit.entity.VCandidateExam;
import com.efe.examSimulator.exam.submission.submit.exception.VExamAlreadySubmittedException;
import com.efe.examSimulator.exam.submission.submit.exception.VExamNotFoundException;
import com.efe.examSimulator.exam.submission.submit.exception.VInvalidExamStatusException;
import com.efe.examSimulator.exam.submission.submit.repository.VCandidateAnswerRepository;
import com.efe.examSimulator.exam.submission.submit.repository.VCandidateExamQuestionRepository;
import com.efe.examSimulator.exam.submission.submit.repository.VCandidateExamRepository;
import com.efe.examSimulator.exam.submission.submit.repository.VExamAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Enhanced service implementation for exam submission operations with answer evaluation and result calculation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VExamSubmissionServiceImpl implements VExamSubmissionService {

    private final VCandidateExamRepository candidateExamRepository;
    private final VCandidateAnswerRepository candidateAnswerRepository;
    private final VCandidateExamQuestionRepository candidateExamQuestionRepository;
    private final VExamAssignmentRepository examAssignmentRepository;

    // NEW: Inject the new services for answer evaluation and result calculation
    private final VAnswerEvaluationService answerEvaluationService;
    private final VExamResultCalculationService examResultCalculationService;

    @Override
    @Transactional
    public VExamSubmissionResponseDto submitExam(Integer candidateExamId, VExamSubmissionRequestDto submissionRequest) {
        log.info("Starting enhanced exam submission for candidateExamId: {}", candidateExamId);

        // Validate exam eligibility
        if (!canSubmitExam(candidateExamId)) {
            throw new VExamNotFoundException(candidateExamId);
        }

        // Get candidate exam
        VCandidateExam candidateExam = candidateExamRepository.findByIdAndNotCompleted(candidateExamId)
                .orElseThrow(() -> new VExamNotFoundException(candidateExamId));

        // Validate exam status
        if (candidateExam.getStatus() == VCandidateExam.ExamStatus.Completed) {
            throw new VExamAlreadySubmittedException(candidateExamId);
        }

        // Validate submitted answers
        if (!validateSubmissionAnswers(candidateExamId, submissionRequest)) {
            throw new VInvalidExamStatusException("Some answers are for questions not assigned to this exam");
        }

        // STEP 1: Save candidate answers (without evaluation)
        List<VCandidateAnswer> candidateAnswers = submissionRequest.getAnswers().stream()
                .map(answerDto -> createCandidateAnswer(candidateExamId, answerDto))
                .collect(Collectors.toList());

        List<VCandidateAnswer> savedAnswers = candidateAnswerRepository.saveAll(candidateAnswers);
        log.info("Saved {} raw answers for candidateExamId: {}", savedAnswers.size(), candidateExamId);

        // STEP 2: Evaluate all answers and update with correct marks
        List<VCandidateAnswer> evaluatedAnswers = answerEvaluationService.evaluateAndUpdateAnswers(savedAnswers);
        log.info("Evaluated {} answers for candidateExamId: {}", evaluatedAnswers.size(), candidateExamId);

        // STEP 3: Calculate final scores
        Integer totalScore = candidateAnswerRepository.calculateTotalScore(candidateExamId);
        log.info("Calculated total score: {} for candidateExamId: {}", totalScore, candidateExamId);

        // STEP 4: Update exam status and end time
        LocalDateTime submissionTime = LocalDateTime.now();
        candidateExamRepository.updateExamStatusAndEndTime(candidateExamId, VCandidateExam.ExamStatus.Completed, submissionTime);

        // STEP 5: Update total score in candidate exam
        candidateExamRepository.updateTotalScore(candidateExamId, totalScore);

        // STEP 6: Update exam assignment status to completed
        updateExamAssignmentStatus(candidateExam.getCandidateId(), candidateExam.getExamId());

        // STEP 7: Calculate and save comprehensive exam results
        VExamResultDto examResult = null;
        try {
            examResult = examResultCalculationService.processAndSaveExamResult(candidateExamId);
            log.info("Successfully calculated and saved exam result for candidateExamId: {} - Pass status: {}",
                    candidateExamId, examResult.getPassed());
        } catch (Exception e) {
            log.error("Error calculating exam result for candidateExamId: {}", candidateExamId, e);
        }

        log.info("Successfully submitted exam for candidateExamId: {} with total score: {}", candidateExamId, totalScore);

        // STEP 8: Build enhanced response with result details
        VExamSubmissionResponseDto.VExamSubmissionResponseDtoBuilder responseBuilder = VExamSubmissionResponseDto.builder()
                .candidateExamId(candidateExamId)
                .status("COMPLETED")
                .message("Exam submitted and evaluated successfully")
                .submittedAt(submissionTime)
                .totalQuestionsAnswered(evaluatedAnswers.size())
                .totalScore(totalScore);

        // Add result details if available
        if (examResult != null) {
            responseBuilder
                    .totalMaxMarks(examResult.getTotalMaxMarks())
                    .percentage(examResult.getOverallPercentage())
                    .passed(examResult.getPassed())
                    .correctAnswers(examResult.getCorrectAnswers())
                    .incorrectAnswers(examResult.getIncorrectAnswers())
                    .resultStatus(examResult.getResultStatus());
        }

        return responseBuilder.build();
    }

    @Override
    public boolean canSubmitExam(Integer candidateExamId) {
        return candidateExamRepository.existsByIdAndValidForSubmission(candidateExamId);
    }

    @Override
    public boolean validateSubmissionAnswers(Integer candidateExamId, VExamSubmissionRequestDto submissionRequest) {
        // Get all question IDs assigned to this candidate exam
        List<Integer> assignedQuestionIds = candidateExamQuestionRepository
                .findQuestionIdsByCandidateExamId(candidateExamId);

        Set<Integer> assignedQuestionIdSet = assignedQuestionIds.stream().collect(Collectors.toSet());

        // Check if all submitted answers are for assigned questions
        return submissionRequest.getAnswers().stream()
                .allMatch(answer -> assignedQuestionIdSet.contains(answer.getQuestionId()));
    }

    /**
     * Create CandidateAnswer entity from DTO (without evaluation - evaluation happens later)
     */
    private VCandidateAnswer createCandidateAnswer(Integer candidateExamId, VQuestionAnswerDto answerDto) {
        VCandidateAnswer candidateAnswer = new VCandidateAnswer();
        candidateAnswer.setCandidateExamId(candidateExamId);
        candidateAnswer.setQuestionId(answerDto.getQuestionId());
        candidateAnswer.setCandidateAnswer(answerDto.getCandidateAnswer());
        candidateAnswer.setIsCorrect(null); // Will be evaluated by answerEvaluationService
        candidateAnswer.setMarks(0); // Will be calculated by answerEvaluationService
        return candidateAnswer;
    }

    /**
     * Update exam assignment status to completed
     */
    private void updateExamAssignmentStatus(Integer candidateId, Integer examId) {
        try {
            examAssignmentRepository.updateStatusToCompleted(candidateId, examId);
            log.info("Updated exam assignment status to COMPLETED for candidateId: {} and examId: {}", candidateId, examId);
        } catch (Exception e) {
            log.warn("Failed to update exam assignment status for candidateId: {} and examId: {}", candidateId, examId, e);
            // Don't fail the entire submission for this
        }
    }
}