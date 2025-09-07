package com.efe.examSimulator.exam.submission.submit.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when attempting to submit an already completed exam
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class VExamAlreadySubmittedException extends RuntimeException {

    public VExamAlreadySubmittedException(String message) {
        super(message);
    }

    public VExamAlreadySubmittedException(String message, Throwable cause) {
        super(message, cause);
    }

    public VExamAlreadySubmittedException(Integer candidateExamId) {
        super(String.format("Exam with candidate exam ID %d has already been submitted and cannot be modified", candidateExamId));
    }
}