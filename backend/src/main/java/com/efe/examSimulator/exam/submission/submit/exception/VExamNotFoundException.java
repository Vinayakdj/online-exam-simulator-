package com.efe.examSimulator.exam.submission.submit.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when candidate exam is not found or invalid
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class VExamNotFoundException extends RuntimeException {

    public VExamNotFoundException(String message) {
        super(message);
    }

    public VExamNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public VExamNotFoundException(Integer candidateExamId) {
        super(String.format("Candidate exam with ID %d not found or not accessible for submission", candidateExamId));
    }
}