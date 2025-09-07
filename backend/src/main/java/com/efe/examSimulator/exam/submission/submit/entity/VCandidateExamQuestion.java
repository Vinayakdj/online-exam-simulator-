package com.efe.examSimulator.exam.submission.submit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Entity mapping for Candidate_Exam_Questions table
 */
@Entity
@Table(name = "Candidate_Exam_Questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(VCandidateExamQuestion.CandidateExamQuestionId.class)
public class VCandidateExamQuestion {

    @Id
    @Column(name = "candidate_exam_id")
    private Integer candidateExamId;

    @Id
    @Column(name = "question_id")
    private Integer questionId;

    @Column(name = "section_id")
    private Integer sectionId;

    /**
     * Composite key class for CandidateExamQuestion
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandidateExamQuestionId implements Serializable {
        private Integer candidateExamId;
        private Integer questionId;
    }
}