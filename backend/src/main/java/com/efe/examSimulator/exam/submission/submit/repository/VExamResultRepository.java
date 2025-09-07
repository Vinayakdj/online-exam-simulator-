package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for ExamResult entity
 */
@Repository
public interface VExamResultRepository extends JpaRepository<VExamResult, Integer> {

    /**
     * Find exam result by candidate exam ID
     */
    Optional<VExamResult> findByCandidateExamId(Integer candidateExamId);

    /**
     * Check if result already exists for a candidate exam
     */
    boolean existsByCandidateExamId(Integer candidateExamId);

    /**
     * Delete existing result for a candidate exam (if re-submission is allowed)
     */
    void deleteByCandidateExamId(Integer candidateExamId);

    /**
     * Find result with pass/fail status
     */
    @Query("SELECT er FROM VExamResult er WHERE er.candidateExamId = :candidateExamId")
    Optional<VExamResult> findResultWithStatus(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Get total score for a candidate exam from results
     */
    @Query("SELECT er.totalScore FROM VExamResult er WHERE er.candidateExamId = :candidateExamId")
    Optional<Integer> getTotalScoreByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Check if candidate passed the exam
     */
    @Query("SELECT er.passed FROM VExamResult er WHERE er.candidateExamId = :candidateExamId")
    Optional<Boolean> isExamPassed(@Param("candidateExamId") Integer candidateExamId);
}