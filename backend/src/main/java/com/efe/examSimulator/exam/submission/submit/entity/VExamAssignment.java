package com.efe.examSimulator.exam.submission.submit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity mapping for Exam_Assignments table
 */
@Entity
@Table(name = "Exam_Assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VExamAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assignment_id")
    private Integer assignmentId;

    @Column(name = "candidate_id", nullable = false)
    private Integer candidateId;

    @Column(name = "exam_id", nullable = false)
    private Integer examId;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;

    /**
     * Enum for assignment status
     */
    public enum AssignmentStatus {
        ASSIGNED,
        STARTED,
        COMPLETED
    }
}