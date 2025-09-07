package com.efe.examSimulator.exam.submission.submit.controller;

import com.efe.examSimulator.exam.submission.submit.dto.VExamSubmissionRequestDto;
import com.efe.examSimulator.exam.submission.submit.dto.VExamSubmissionResponseDto;
import com.efe.examSimulator.exam.submission.submit.exception.VExamAlreadySubmittedException;
import com.efe.examSimulator.exam.submission.submit.exception.VExamNotFoundException;
import com.efe.examSimulator.exam.submission.submit.exception.VInvalidExamStatusException;
import com.efe.examSimulator.exam.submission.submit.service.VExamSubmissionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for exam submission operations
 */
@RestController
@RequiredArgsConstructor
@Validated
@Slf4j
public class VExamSubmissionController {

    private final VExamSubmissionService examSubmissionService;

    /**
     * Submitting  exam answers for a candidate
     *
     * @param candidateExamId The ID of the candidate exam
     * @param submissionRequest The request containing question answers
     * @return ResponseEntity with submission response
     */
    @PostMapping("/{candidateExamId}/submit")
    public ResponseEntity<VExamSubmissionResponseDto> submitExam(
            @PathVariable @NotNull Integer candidateExamId,
            @RequestBody @Valid VExamSubmissionRequestDto submissionRequest) {

        log.info("Received exam submission request for candidateExamId: {} with {} answers",
                candidateExamId, submissionRequest.getAnswers().size());

        try {
            VExamSubmissionResponseDto response = examSubmissionService.submitExam(candidateExamId, submissionRequest);
            log.info("Successfully processed exam submission for candidateExamId: {}", candidateExamId);
            return ResponseEntity.ok(response);

        } catch (VExamNotFoundException e) {
            log.error("Exam not found for candidateExamId: {}", candidateExamId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(candidateExamId, "EXAM_NOT_FOUND", e.getMessage()));

        } catch (VExamAlreadySubmittedException e) {
            log.error("Exam already submitted for candidateExamId: {}", candidateExamId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(candidateExamId, "EXAM_ALREADY_SUBMITTED", e.getMessage()));

        } catch (VInvalidExamStatusException e) {
            log.error("Invalid exam status for candidateExamId: {}", candidateExamId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(candidateExamId, "INVALID_EXAM_STATUS", e.getMessage()));

        } catch (Exception e) {
            log.error("Unexpected error during exam submission for candidateExamId: {}", candidateExamId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse(candidateExamId, "INTERNAL_ERROR", "An unexpected error occurred"));
        }
    }

    /**
     * Check if exam can be submitted
     *
     * @param candidateExamId The ID of the candidate exam
     * @return ResponseEntity indicating if exam can be submitted
     */
    @GetMapping("/{candidateExamId}/can-submit")
    public ResponseEntity<Boolean> canSubmitExam(@PathVariable @NotNull Integer candidateExamId) {
        log.info("Checking if exam can be submitted for candidateExamId: {}", candidateExamId);

        boolean canSubmit = examSubmissionService.canSubmitExam(candidateExamId);
        log.info("Exam submission check for candidateExamId: {} - Result: {}", candidateExamId, canSubmit);

        return ResponseEntity.ok(canSubmit);
    }

    /**
     * Global exception handler for validation errors
     */
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<VExamSubmissionResponseDto> handleValidationException(
            org.springframework.web.bind.MethodArgumentNotValidException e) {

        log.error("Validation error in exam submission request", e);

        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Validation failed");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse(null, "VALIDATION_ERROR", errorMessage));
    }

    /**
     * Creating  error response
     */
    private VExamSubmissionResponseDto createErrorResponse(Integer candidateExamId, String status, String message) {
        return VExamSubmissionResponseDto.builder()
                .candidateExamId(candidateExamId)
                .status(status)
                .message(message)
                .submittedAt(null)
                .totalQuestionsAnswered(0)
                .totalScore(0)
                .build();
    }
}