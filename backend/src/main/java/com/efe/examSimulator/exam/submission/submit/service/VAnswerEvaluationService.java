package com.efe.examSimulator.exam.submission.submit.service;

import com.efe.examSimulator.exam.submission.submit.entity.VCandidateAnswer;
import com.efe.examSimulator.exam.submission.submit.entity.VQuestion;

import java.util.List;

/**
 * Service interface for evaluating candidate answers
 */
public interface VAnswerEvaluationService {

    /**
     * Evaluate a single candidate answer against the correct answer
     *
     * @param candidateAnswer The candidate's answer entity
     * @param question The question entity with details
     * @return Updated candidate answer with is_correct and marks set
     */
    VCandidateAnswer evaluateAnswer(VCandidateAnswer candidateAnswer, VQuestion question);

    /**
     * Evaluate all candidate answers for a specific exam
     *
     * @param candidateExamId The ID of the candidate exam
     * @return List of evaluated candidate answers
     */
    List<VCandidateAnswer> evaluateAllAnswers(Integer candidateExamId);

    /**
     * Check if a candidate's answer is correct for MCQ questions
     *
     * @param questionId The question ID
     * @param candidateAnswer The candidate's answer text
     * @return true if answer is correct, false otherwise
     */
    boolean isMCQAnswerCorrect(Integer questionId, String candidateAnswer);

    /**
     * Check if a candidate's answer is correct for True/False questions
     *
     * @param questionId The question ID
     * @param candidateAnswer The candidate's answer text
     * @return true if answer is correct, false otherwise
     */
    boolean isTrueFalseAnswerCorrect(Integer questionId, String candidateAnswer);

    /**
     * Evaluate short answer questions (basic implementation)
     * Note: This can be enhanced with more sophisticated matching algorithms
     *
     * @param questionId The question ID
     * @param candidateAnswer The candidate's answer text
     * @return true if answer is considered correct, false otherwise
     */
    boolean isShortAnswerCorrect(Integer questionId, String candidateAnswer);

    /**
     * Calculate marks for a specific answer based on question type and correctness
     *
     * @param question The question entity
     * @param isCorrect Whether the answer is correct
     * @return Marks to be awarded
     */
    Integer calculateMarks(VQuestion question, boolean isCorrect);

    /**
     * Bulk evaluate answers and update the database
     *
     * @param candidateAnswers List of candidate answers to evaluate
     * @return List of evaluated and updated candidate answers
     */
    List<VCandidateAnswer> evaluateAndUpdateAnswers(List<VCandidateAnswer> candidateAnswers);
}