package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VCandidateAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for CandidateAnswer entity
 */
@Repository
public interface VCandidateAnswerRepository extends JpaRepository<VCandidateAnswer, Integer> {

    /**
     * Find all answers for a specific candidate exam
     */
    List<VCandidateAnswer> findByCandidateExamId(Integer candidateExamId);

    /**
     * Find specific answer by candidate exam ID and question ID
     */
    Optional<VCandidateAnswer> findByCandidateExamIdAndQuestionId(Integer candidateExamId, Integer questionId);

    /**
     * Check if answer already exists for a specific question in candidate exam
     */
    boolean existsByCandidateExamIdAndQuestionId(Integer candidateExamId, Integer questionId);

    /**
     * Count total answered questions for a candidate exam
     */
    @Query("SELECT COUNT(ca) FROM VCandidateAnswer ca WHERE ca.candidateExamId = :candidateExamId")
    Long countAnsweredQuestions(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Calculate total score for a candidate exam
     */
    @Query("SELECT COALESCE(SUM(ca.marks), 0) FROM VCandidateAnswer ca WHERE ca.candidateExamId = :candidateExamId")
    Integer calculateTotalScore(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Delete existing answers for a candidate exam (if re-submission is allowed)
     */
    void deleteByCandidateExamId(Integer candidateExamId);
}