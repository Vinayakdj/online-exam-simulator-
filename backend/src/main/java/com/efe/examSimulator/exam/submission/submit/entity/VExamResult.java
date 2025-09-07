package com.efe.examSimulator.exam.submission.submit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity mapping for Exam_Results table
 */
@Entity
@Table(name = "Exam_Results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Integer resultId;

    @Column(name = "candidate_exam_id", nullable = false)
    private Integer candidateExamId;

    @Column(name = "total_score")
    private Integer totalScore;

    @Column(name = "section_scores", columnDefinition = "JSON")
    private String sectionScores;

    @Column(name = "passed")
    private Boolean passed;

    @Column(name = "result_date")
    private LocalDateTime resultDate;

    @PrePersist
    protected void onCreate() {
        if (resultDate == null) {
            resultDate = LocalDateTime.now();
        }
    }
}