package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VExamAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for ExamAssignment entity
 */
@Repository
public interface VExamAssignmentRepository extends JpaRepository<VExamAssignment, Integer> {

    /**
     * Find exam assignment by candidate ID and exam ID
     */
    Optional<VExamAssignment> findByCandidateIdAndExamId(Integer candidateId, Integer examId);

    /**
     * Find exam assignment by candidate exam ID (joining with candidate exam table)
     */
    @Query("SELECT ea FROM VExamAssignment ea " +
            "JOIN VCandidateExam ce ON ea.candidateId = ce.candidateId AND ea.examId = ce.examId " +
            "WHERE ce.candidateExamId = :candidateExamId")
    Optional<VExamAssignment> findByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Update assignment status to COMPLETED
     */
    @Modifying
    @Query("UPDATE VExamAssignment ea SET ea.status = 'COMPLETED' " +
            "WHERE ea.candidateId = :candidateId AND ea.examId = :examId")
    void updateStatusToCompleted(@Param("candidateId") Integer candidateId,
                                 @Param("examId") Integer examId);

    /**
     * Check if candidate has valid assignment for the exam
     */
    @Query("SELECT COUNT(ea) > 0 FROM VExamAssignment ea " +
            "WHERE ea.candidateId = :candidateId AND ea.examId = :examId " +
            "AND ea.status IN ('ASSIGNED', 'STARTED')")
    boolean hasValidAssignment(@Param("candidateId") Integer candidateId,
                               @Param("examId") Integer examId);
}