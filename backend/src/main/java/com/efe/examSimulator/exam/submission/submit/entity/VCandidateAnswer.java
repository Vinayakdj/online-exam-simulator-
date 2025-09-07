package com.efe.examSimulator.exam.submission.submit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity mapping for Candidate_Answers table
 */
@Entity
@Table(name = "Candidate_Answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VCandidateAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "answer_id")
    private Integer answerId;

    @Column(name = "candidate_exam_id", nullable = false)
    private Integer candidateExamId;

    @Column(name = "question_id", nullable = false)
    private Integer questionId;

    @Column(name = "candidate_answer", columnDefinition = "TEXT")
    private String candidateAnswer;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "marks")
    private Integer marks = 0;
}