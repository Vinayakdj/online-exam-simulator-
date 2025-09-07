package com.efe.examSimulator.exam.submission.submit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for section-wise score information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VSectionScoreDto {

    private Integer sectionId;
    private String sectionName;
    private Integer obtainedMarks;
    private Integer totalMarks;
    private Integer questionsAttempted;
    private Integer totalQuestions;
    private Double percentage;

    /**
     * Constructor for basic section score
     */
    public VSectionScoreDto(Integer sectionId, Integer obtainedMarks, Integer totalMarks) {
        this.sectionId = sectionId;
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
        this.percentage = totalMarks > 0 ? (obtainedMarks * 100.0) / totalMarks : 0.0;
    }

    /**
     * Calculate percentage if not already calculated
     */
    public Double getPercentage() {
        if (percentage == null && totalMarks != null && totalMarks > 0) {
            percentage = (obtainedMarks * 100.0) / totalMarks;
        }
        return percentage != null ? percentage : 0.0;
    }
}