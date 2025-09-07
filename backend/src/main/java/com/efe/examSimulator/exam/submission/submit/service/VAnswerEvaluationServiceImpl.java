package com.efe.examSimulator.exam.submission.submit.service;

import com.efe.examSimulator.exam.submission.submit.entity.VCandidateAnswer;
import com.efe.examSimulator.exam.submission.submit.entity.VChoice;
import com.efe.examSimulator.exam.submission.submit.entity.VQuestion;
import com.efe.examSimulator.exam.submission.submit.repository.VCandidateAnswerRepository;
import com.efe.examSimulator.exam.submission.submit.repository.VChoiceRepository;
import com.efe.examSimulator.exam.submission.submit.repository.VQuestionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service implementation for evaluating candidate answers
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VAnswerEvaluationServiceImpl implements VAnswerEvaluationService {

    private final VQuestionRepository questionRepository;
    private final VChoiceRepository choiceRepository;
    private final VCandidateAnswerRepository candidateAnswerRepository;

    @Override
    public VCandidateAnswer evaluateAnswer(VCandidateAnswer candidateAnswer, VQuestion question) {
        log.debug("Evaluating answer for questionId: {} of type: {}",
                question.getQuestionId(), question.getQuestionType());

        boolean isCorrect = false;

        try {
            switch (question.getQuestionType()) {
                case MCQ:
                    isCorrect = isMCQAnswerCorrect(question.getQuestionId(), candidateAnswer.getCandidateAnswer());
                    break;
                case TRUE_FALSE:
                    isCorrect = isTrueFalseAnswerCorrect(question.getQuestionId(), candidateAnswer.getCandidateAnswer());
                    break;
                case SHORT_ANSWER:
                    isCorrect = isShortAnswerCorrect(question.getQuestionId(), candidateAnswer.getCandidateAnswer());
                    break;
                default:
                    log.warn("Unknown question type: {} for questionId: {}",
                            question.getQuestionType(), question.getQuestionId());
                    isCorrect = false;
            }
        } catch (Exception e) {
            log.error("Error evaluating answer for questionId: {}", question.getQuestionId(), e);
            isCorrect = false;
        }

        // Update candidate answer
        candidateAnswer.setIsCorrect(isCorrect);
        candidateAnswer.setMarks(calculateMarks(question, isCorrect));

        log.debug("Answer evaluation result for questionId: {} - Correct: {}, Marks: {}",
                question.getQuestionId(), isCorrect, candidateAnswer.getMarks());

        return candidateAnswer;
    }

    @Override
    @Transactional
    public List<VCandidateAnswer> evaluateAllAnswers(Integer candidateExamId) {
        log.info("Starting evaluation of all answers for candidateExamId: {}", candidateExamId);

        // Get all candidate answers
        List<VCandidateAnswer> candidateAnswers = candidateAnswerRepository.findByCandidateExamId(candidateExamId);

        if (candidateAnswers.isEmpty()) {
            log.warn("No answers found for candidateExamId: {}", candidateExamId);
            return candidateAnswers;
        }

        // Get all questions for these answers
        List<Integer> questionIds = candidateAnswers.stream()
                .map(VCandidateAnswer::getQuestionId)
                .collect(Collectors.toList());

        Map<Integer, VQuestion> questionMap = questionRepository.findByQuestionIdIn(questionIds)
                .stream()
                .collect(Collectors.toMap(VQuestion::getQuestionId, q -> q));

        // Evaluate each answer
        List<VCandidateAnswer> evaluatedAnswers = candidateAnswers.stream()
                .map(answer -> {
                    VQuestion question = questionMap.get(answer.getQuestionId());
                    if (question != null) {
                        return evaluateAnswer(answer, question);
                    } else {
                        log.warn("Question not found for questionId: {}", answer.getQuestionId());
                        answer.setIsCorrect(false);
                        answer.setMarks(0);
                        return answer;
                    }
                })
                .collect(Collectors.toList());

        log.info("Completed evaluation of {} answers for candidateExamId: {}",
                evaluatedAnswers.size(), candidateExamId);

        return evaluatedAnswers;
    }

    @Override
    public boolean isMCQAnswerCorrect(Integer questionId, String candidateAnswer) {
        if (candidateAnswer == null || candidateAnswer.trim().isEmpty()) {
            return false;
        }

        String trimmedAnswer = candidateAnswer.trim();

        // Check if the candidate answer matches any correct choice
        return choiceRepository.findByQuestionIdAndChoiceText(questionId, trimmedAnswer)
                .map(VChoice::getIsCorrect)
                .orElse(false);
    }

    @Override
    public boolean isTrueFalseAnswerCorrect(Integer questionId, String candidateAnswer) {
        if (candidateAnswer == null || candidateAnswer.trim().isEmpty()) {
            return false;
        }

        String trimmedAnswer = candidateAnswer.trim().toLowerCase();

        // Normalize common variations
        String normalizedAnswer = normalizeTrueFalseAnswer(trimmedAnswer);

        return choiceRepository.getCorrectAnswerText(questionId)
                .map(correctAnswer -> normalizedAnswer.equals(normalizeTrueFalseAnswer(correctAnswer.toLowerCase())))
                .orElse(false);
    }

    @Override
    public boolean isShortAnswerCorrect(Integer questionId, String candidateAnswer) {
        if (candidateAnswer == null || candidateAnswer.trim().isEmpty()) {
            return false;
        }

        // Basic implementation: exact match (case-insensitive)
        // This can be enhanced with more sophisticated matching algorithms
        return choiceRepository.getCorrectAnswerText(questionId)
                .map(correctAnswer -> candidateAnswer.trim().equalsIgnoreCase(correctAnswer.trim()))
                .orElse(false);
    }

    @Override
    public Integer calculateMarks(VQuestion question, boolean isCorrect) {
        if (isCorrect) {
            return question.getMarks() != null ? question.getMarks() : 1;
        }
        return 0;
    }

    @Override
    @Transactional
    public List<VCandidateAnswer> evaluateAndUpdateAnswers(List<VCandidateAnswer> candidateAnswers) {
        log.info("Evaluating and updating {} candidate answers", candidateAnswers.size());

        // Get all unique question IDs
        List<Integer> questionIds = candidateAnswers.stream()
                .map(VCandidateAnswer::getQuestionId)
                .distinct()
                .collect(Collectors.toList());

        // Fetch all questions in one query
        Map<Integer, VQuestion> questionMap = questionRepository.findByQuestionIdIn(questionIds)
                .stream()
                .collect(Collectors.toMap(VQuestion::getQuestionId, q -> q));

        // Evaluate each answer
        List<VCandidateAnswer> evaluatedAnswers = candidateAnswers.stream()
                .map(answer -> {
                    VQuestion question = questionMap.get(answer.getQuestionId());
                    if (question != null) {
                        return evaluateAnswer(answer, question);
                    } else {
                        log.warn("Question not found for questionId: {}", answer.getQuestionId());
                        answer.setIsCorrect(false);
                        answer.setMarks(0);
                        return answer;
                    }
                })
                .collect(Collectors.toList());

        // Save all evaluated answers
        List<VCandidateAnswer> savedAnswers = candidateAnswerRepository.saveAll(evaluatedAnswers);

        log.info("Successfully evaluated and updated {} candidate answers", savedAnswers.size());

        return savedAnswers;
    }

    /**
     * Normalize True/False answers to handle common variations
     */
    private String normalizeTrueFalseAnswer(String answer) {
        if (answer == null) return "";

        String normalized = answer.toLowerCase().trim();

        // Handle common variations
        switch (normalized) {
            case "true":
            case "t":
            case "yes":
            case "y":
            case "1":
                return "true";
            case "false":
            case "f":
            case "no":
            case "n":
            case "0":
                return "false";
            default:
                return normalized;
        }
    }
}