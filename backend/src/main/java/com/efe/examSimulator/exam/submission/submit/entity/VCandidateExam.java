package com.efe.examSimulator.exam.submission.submit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "Candidate_Exams")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VCandidateExam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidate_exam_id")
    private Integer candidateExamId;

    @Column(name = "candidate_id", nullable = false)
    private Integer candidateId;

    @Column(name = "exam_id", nullable = false)
    private Integer examId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ExamStatus status = ExamStatus.Pending;

    @Column(name = "total_score")
    private Integer totalScore;

    public enum ExamStatus {
        Started,
        Completed,
        Pending
    }
}