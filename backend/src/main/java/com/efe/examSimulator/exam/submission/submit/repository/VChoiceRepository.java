package com.efe.examSimulator.exam.submission.submit.repository;

import com.efe.examSimulator.exam.submission.submit.entity.VChoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Choice entity
 */
@Repository
public interface VChoiceRepository extends JpaRepository<VChoice, Integer> {

    /**
     * Find all choices for a specific question
     */
    List<VChoice> findByQuestionId(Integer questionId);

    /**
     * Find all choices for multiple questions
     */
    List<VChoice> findByQuestionIdIn(List<Integer> questionIds);

    /**
     * Find the correct choice for a specific question (for MCQ)
     */
    @Query("SELECT c FROM VChoice c WHERE c.questionId = :questionId AND c.isCorrect = true")
    Optional<VChoice> findCorrectChoiceByQuestionId(@Param("questionId") Integer questionId);

    /**
     * Find all correct choices for multiple questions
     */
    @Query("SELECT c FROM VChoice c WHERE c.questionId IN :questionIds AND c.isCorrect = true")
    List<VChoice> findCorrectChoicesByQuestionIds(@Param("questionIds") List<Integer> questionIds);

    /**
     * Check if a choice exists and is correct for a question
     */
    @Query("SELECT (COUNT(c) > 0) FROM VChoice c WHERE c.questionId = :questionId AND c.choiceText = :choiceText AND c.isCorrect = true")
    boolean isChoiceCorrect(@Param("questionId") Integer questionId, @Param("choiceText") String choiceText);

    /**
     * Get correct answer text for a question (useful for True/False questions)
     */
    @Query("SELECT c.choiceText FROM VChoice c WHERE c.questionId = :questionId AND c.isCorrect = true")
    Optional<String> getCorrectAnswerText(@Param("questionId") Integer questionId);

    /**
     * Count total choices for a question
     */
    Long countByQuestionId(Integer questionId);

    /**
     * Find choice by question ID and choice text (exact match)
     */
    @Query("SELECT c FROM VChoice c WHERE c.questionId = :questionId AND TRIM(LOWER(c.choiceText)) = TRIM(LOWER(:choiceText))")
    Optional<VChoice> findByQuestionIdAndChoiceText(@Param("questionId") Integer questionId, @Param("choiceText") String choiceText);
}