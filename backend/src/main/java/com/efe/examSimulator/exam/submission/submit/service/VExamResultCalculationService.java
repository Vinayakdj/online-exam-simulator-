package com.efe.examSimulator.exam.submission.submit.service;

import com.efe.examSimulator.exam.submission.submit.dto.VExamResultDto;
import com.efe.examSimulator.exam.submission.submit.dto.VSectionScoreDto;
import com.efe.examSimulator.exam.submission.submit.entity.VExamResult;

import java.util.List;

/**
 * Service interface for calculating and managing exam results
 */
public interface VExamResultCalculationService {

    /**
     * Calculate complete exam result for a candidate exam
     *
     * @param candidateExamId The ID of the candidate exam
     * @return Complete exam result DTO with all calculations
     */
    VExamResultDto calculateExamResult(Integer candidateExamId);

    /**
     * Calculate section-wise scores for a candidate exam
     *
     * @param candidateExamId The ID of the candidate exam
     * @return List of section scores
     */
    List<VSectionScoreDto> calculateSectionScores(Integer candidateExamId);

    /**
     * Calculate total obtained marks for a candidate exam
     *
     * @param candidateExamId The ID of the candidate exam
     * @return Total marks obtained by candidate
     */
    Integer calculateTotalObtainedMarks(Integer candidateExamId);

    /**
     * Calculate total maximum marks for a candidate exam
     *
     * @param candidateExamId The ID of the candidate exam
     * @return Total maximum marks possible for the exam
     */
    Integer calculateTotalMaxMarks(Integer candidateExamId);

    /**
     * Determine if candidate passed the exam based on passing criteria
     *
     * @param candidateExamId The ID of the candidate exam
     * @param obtainedMarks Total marks obtained
     * @param totalMarks Total possible marks
     * @return true if candidate passed, false otherwise
     */
    boolean determinePassStatus(Integer candidateExamId, Integer obtainedMarks, Integer totalMarks);

    /**
     * Save exam result to database
     *
     * @param examResultDto The exam result DTO to save
     * @return Saved exam result entity
     */
    VExamResult saveExamResult(VExamResultDto examResultDto);

    /**
     * Get passing marks/percentage for an exam (configurable)
     *
     * @param examId The exam ID
     * @return Minimum marks required to pass
     */
    Integer getPassingMarks(Integer examId);

    /**
     * Convert section scores to JSON string for database storage
     *
     * @param sectionScores List of section scores
     * @return JSON string representation
     */
    String convertSectionScoresToJson(List<VSectionScoreDto> sectionScores);

    /**
     * Convert JSON string back to section scores list
     *
     * @param sectionScoresJson JSON string from database
     * @return List of section scores
     */
    List<VSectionScoreDto> parseSectionScoresFromJson(String sectionScoresJson);

    /**
     * Calculate and save complete exam result
     *
     * @param candidateExamId The ID of the candidate exam
     * @return Complete exam result with all calculations
     */
    VExamResultDto processAndSaveExamResult(Integer candidateExamId);

    /**
     * Get existing exam result if available
     *
     * @param candidateExamId The ID of the candidate exam
     * @return Existing exam result or null if not found
     */
    VExamResultDto getExistingExamResult(Integer candidateExamId);

    /**
     * Calculate question statistics (attempted, correct, incorrect)
     *
     * @param candidateExamId The ID of the candidate exam
     * @return Array with [totalQuestions, attempted, correct, incorrect]
     */
    int[] calculateQuestionStatistics(Integer candidateExamId);
}