package com.efe.examSimulator.exam.submission.submit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Enhanced DTO for exam submission response with detailed result information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VExamSubmissionResponseDto {

    // Basic submission info
    private Integer candidateExamId;
    private String status;
    private String message;
    private LocalDateTime submittedAt;
    private Integer totalQuestionsAnswered;

    // Score information
    private Integer totalScore;
    private Integer totalMaxMarks;
    private Double percentage;

    // Result information
    private Boolean passed;
    private String resultStatus; // PASS, FAIL, PENDING
    private Integer correctAnswers;
    private Integer incorrectAnswers;
    private Integer unansweredQuestions;

    // Additional result details
    private Integer passingMarks;
    private String remarks;

    /**
     * Calculate percentage if not already set
     */
    public Double getPercentage() {
        if (percentage == null && totalMaxMarks != null && totalMaxMarks > 0) {
            percentage = (totalScore * 100.0) / totalMaxMarks;
        }
        return percentage != null ? percentage : 0.0;
    }

    /**
     * Calculate unanswered questions if not already set
     */
    public Integer getUnansweredQuestions() {
        if (unansweredQuestions == null && totalQuestionsAnswered != null) {
            // This would need total questions assigned, for now we'll use what we have
            unansweredQuestions = 0; // Can be enhanced if total questions info is available
        }
        return unansweredQuestions != null ? unansweredQuestions : 0;
    }

    /**
     * Get result status based on passed flag if not explicitly set
     */
    public String getResultStatus() {
        if (resultStatus == null) {
            if (passed != null) {
                resultStatus = passed ? "PASS" : "FAIL";
            } else {
                resultStatus = "COMPLETED";
            }
        }
        return resultStatus;
    }

    /**
     * Generate default remarks if not set
     */
    public String getRemarks() {
        if (remarks == null && percentage != null) {
            if (passed != null && passed) {
                if (percentage >= 90) {
                    remarks = "Excellent performance";
                } else if (percentage >= 80) {
                    remarks = "Very good performance";
                } else {
                    remarks = "Good performance";
                }
            } else {
                remarks = "Needs improvement";
            }
        }
        return remarks;
    }
}