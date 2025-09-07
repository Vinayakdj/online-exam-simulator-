package com.efe.examSimulator.exam.submission.submit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for comprehensive exam result information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VExamResultDto {

    private Integer resultId;
    private Integer candidateExamId;
    private Integer candidateId;
    private Integer examId;
    private String examName;

    // Score Information
    private Integer totalObtainedMarks;
    private Integer totalMaxMarks;
    private Double overallPercentage;
    private Boolean passed;
    private Integer passingMarks;

    // Question Statistics
    private Integer totalQuestions;
    private Integer questionsAttempted;
    private Integer correctAnswers;
    private Integer incorrectAnswers;
    private Integer unansweredQuestions;

    // Section-wise breakdown
    private List<VSectionScoreDto> sectionScores;

    // Timing Information
    private LocalDateTime examStartTime;
    private LocalDateTime examEndTime;
    private LocalDateTime resultCalculatedAt;
    private Long timeTakenMinutes;

    // Result Status
    private String resultStatus; // PASS, FAIL, PENDING
    private String remarks;

    /**
     * Calculate overall percentage if not already calculated
     */
    public Double getOverallPercentage() {
        if (overallPercentage == null && totalMaxMarks != null && totalMaxMarks > 0) {
            overallPercentage = (totalObtainedMarks * 100.0) / totalMaxMarks;
        }
        return overallPercentage != null ? overallPercentage : 0.0;
    }

    /**
     * Calculate time taken in minutes
     */
    public Long getTimeTakenMinutes() {
        if (timeTakenMinutes == null && examStartTime != null && examEndTime != null) {
            timeTakenMinutes = java.time.Duration.between(examStartTime, examEndTime).toMinutes();
        }
        return timeTakenMinutes != null ? timeTakenMinutes : 0L;
    }

    /**
     * Determine result status based on pass/fail
     */
    public String getResultStatus() {
        if (resultStatus == null) {
            if (passed != null) {
                resultStatus = passed ? "PASS" : "FAIL";
            } else {
                resultStatus = "PENDING";
            }
        }
        return resultStatus;
    }
}