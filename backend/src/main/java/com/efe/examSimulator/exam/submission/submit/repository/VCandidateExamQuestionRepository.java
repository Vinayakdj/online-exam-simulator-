package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VCandidateExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for CandidateExamQuestion entity
 */
@Repository
public interface VCandidateExamQuestionRepository extends JpaRepository<VCandidateExamQuestion, VCandidateExamQuestion.CandidateExamQuestionId> {

    /**
     * Find all questions assigned to a specific candidate exam
     */
    List<VCandidateExamQuestion> findByCandidateExamId(Integer candidateExamId);

    /**
     * Get list of question IDs for a candidate exam
     */
    @Query("SELECT ceq.questionId FROM VCandidateExamQuestion ceq WHERE ceq.candidateExamId = :candidateExamId")
    List<Integer> findQuestionIdsByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Check if a specific question is assigned to candidate exam
     */
    boolean existsByCandidateExamIdAndQuestionId(Integer candidateExamId, Integer questionId);

    /**
     * Count total questions assigned to candidate exam
     */
    @Query("SELECT COUNT(ceq) FROM VCandidateExamQuestion ceq WHERE ceq.candidateExamId = :candidateExamId")
    Long countQuestionsByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Find questions by section for a candidate exam
     */
    List<VCandidateExamQuestion> findByCandidateExamIdAndSectionId(Integer candidateExamId, Integer sectionId);

    /**
     * Get distinct section IDs for a candidate exam
     */
    @Query("SELECT DISTINCT ceq.sectionId FROM VCandidateExamQuestion ceq WHERE ceq.candidateExamId = :candidateExamId")
    List<Integer> findDistinctSectionIdsByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);
}