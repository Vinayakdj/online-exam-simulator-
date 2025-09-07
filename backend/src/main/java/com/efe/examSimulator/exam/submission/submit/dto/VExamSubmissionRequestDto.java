package com.efe.examSimulator.exam.submission.submit.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for exam submission request containing array of question-answer pairs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VExamSubmissionRequestDto {

    @NotNull(message = "Answers list cannot be null")
    @NotEmpty(message = "Answers list cannot be empty")
    @Valid
    private List<VQuestionAnswerDto> answers;
}