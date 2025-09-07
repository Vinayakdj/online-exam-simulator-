package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VCandidateExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository interface for CandidateExam entity
 */
@Repository
public interface VCandidateExamRepository extends JpaRepository<VCandidateExam, Integer> {

    /**
     * Find candidate exam by candidate exam ID and ensure it's not completed
     */
    @Query("SELECT ce FROM VCandidateExam ce WHERE ce.candidateExamId = :candidateExamId AND ce.status != 'COMPLETED'")
    Optional<VCandidateExam> findByIdAndNotCompleted(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Update exam status and end time
     */
    @Modifying
    @Query("UPDATE VCandidateExam ce SET ce.status = :status, ce.endTime = :endTime WHERE ce.candidateExamId = :candidateExamId")
    void updateExamStatusAndEndTime(@Param("candidateExamId") Integer candidateExamId,
                                    @Param("status") VCandidateExam.ExamStatus status,
                                    @Param("endTime") LocalDateTime endTime);

    /**
     * Update total score for completed exam
     */
    @Modifying
    @Query("UPDATE VCandidateExam ce SET ce.totalScore = :totalScore WHERE ce.candidateExamId = :candidateExamId")
    void updateTotalScore(@Param("candidateExamId") Integer candidateExamId,
                          @Param("totalScore") Integer totalScore);

    /**
     * Check if exam exists and is in valid state for submission
     */
    @Query("SELECT (COUNT(ce) > 0) FROM VCandidateExam ce WHERE ce.candidateExamId = :candidateExamId AND ce.status IN ('STARTED', 'PENDING')")
    boolean existsByIdAndValidForSubmission(@Param("candidateExamId") Integer candidateExamId);
}