package com.efe.examSimulator.exam.submission.submit.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when exam is in invalid status for submission
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class VInvalidExamStatusException extends RuntimeException {

    public VInvalidExamStatusException(String message) {
        super(message);
    }

    public VInvalidExamStatusException(String message, Throwable cause) {
        super(message, cause);
    }

    public VInvalidExamStatusException(Integer candidateExamId, String currentStatus) {
        super(String.format("Exam with candidate exam ID %d is in '%s' status and cannot be submitted. Only STARTED or PENDING exams can be submitted",
                candidateExamId, currentStatus));
    }

    public VInvalidExamStatusException(Integer candidateExamId, String currentStatus, String expectedStatus) {
        super(String.format("Exam with candidate exam ID %d is in '%s' status but expected '%s' status for submission",
                candidateExamId, currentStatus, expectedStatus));
    }
}