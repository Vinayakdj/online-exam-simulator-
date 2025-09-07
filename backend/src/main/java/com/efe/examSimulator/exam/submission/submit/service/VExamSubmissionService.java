package com.efe.examSimulator.exam.submission.submit.service;

import com.efe.examSimulator.exam.submission.submit.dto.VExamSubmissionRequestDto;
import com.efe.examSimulator.exam.submission.submit.dto.VExamSubmissionResponseDto;

/**
 * Service interface for exam submission operations
 */
public interface VExamSubmissionService {

    /**
     * Submit exam answers for a candidate
     *
     * @param candidateExamId The ID of the candidate exam
     * @param submissionRequest The submission request containing answers
     * @return ExamSubmissionResponseDto containing submission details
     * @throws VExamNotFoundException if exam is not found
     * @throws VExamAlreadySubmittedException if exam is already submitted
     * @throws VInvalidExamStatusException if exam status is invalid for submission
     */
    VExamSubmissionResponseDto submitExam(Integer candidateExamId, VExamSubmissionRequestDto submissionRequest);

    /**
     * Validate if exam can be submitted
     *
     * @param candidateExamId The ID of the candidate exam
     * @return true if exam can be submitted, false otherwise
     */
    boolean canSubmitExam(Integer candidateExamId);

    /**
     * Validate submitted answers against assigned questions
     *
     * @param candidateExamId The ID of the candidate exam
     * @param submissionRequest The submission request containing answers
     * @return true if all answers are for valid questions, false otherwise
     */
    boolean validateSubmissionAnswers(Integer candidateExamId, VExamSubmissionRequestDto submissionRequest);
}