package com.efe.examSimulator.exam.submission.submit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * DTO for individual question-answer pair in exam submission
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VQuestionAnswerDto {

    @NotNull(message = "Question ID cannot be null")
    private Integer questionId;

    @NotBlank(message = "Candidate answer cannot be blank")
    private String candidateAnswer;
}