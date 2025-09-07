package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Question entity
 */
@Repository
public interface VQuestionRepository extends JpaRepository<VQuestion, Integer> {

    /**
     * Find question by question ID
     */
    Optional<VQuestion> findByQuestionId(Integer questionId);

    /**
     * Find all questions for a list of question IDs
     */
    List<VQuestion> findByQuestionIdIn(List<Integer> questionIds);

    /**
     * Find questions by section ID
     */
    List<VQuestion> findBySectionId(Integer sectionId);

    /**
     * Get question with its type and marks for answer evaluation
     */
    @Query("SELECT q FROM VQuestion q WHERE q.questionId = :questionId")
    Optional<VQuestion> findQuestionForEvaluation(@Param("questionId") Integer questionId);

    /**
     * Get questions with their details for a candidate exam
     */
    @Query("SELECT q FROM VQuestion q " +
            "WHERE q.questionId IN " +
            "(SELECT ceq.questionId FROM VCandidateExamQuestion ceq WHERE ceq.candidateExamId = :candidateExamId)")
    List<VQuestion> findQuestionsByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Get total marks for all questions in a candidate exam
     */
    @Query("SELECT SUM(q.marks) FROM VQuestion q " +
            "WHERE q.questionId IN " +
            "(SELECT ceq.questionId FROM VCandidateExamQuestion ceq WHERE ceq.candidateExamId = :candidateExamId)")
    Integer getTotalMarksByCandidateExamId(@Param("candidateExamId") Integer candidateExamId);

    /**
     * Get total marks by section for a candidate exam
     */
    @Query("SELECT q.sectionId, SUM(q.marks) FROM VQuestion q " +
            "WHERE q.questionId IN " +
            "(SELECT ceq.questionId FROM VCandidateExamQuestion ceq WHERE ceq.candidateExamId = :candidateExamId) " +
            "GROUP BY q.sectionId")
    List<Object[]> getTotalMarksBySectionForCandidateExam(@Param("candidateExamId") Integer candidateExamId);
}