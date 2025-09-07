package com.efe.examSimulator.exam.submission.submit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity mapping for Choices table
 */
@Entity
@Table(name = "Choices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VChoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "choice_id")
    private Integer choiceId;

    @Column(name = "question_id", nullable = false)
    private Integer questionId;

    @Column(name = "choice_text", nullable = false)
    private String choiceText;

    @Column(name = "is_correct")
    private Boolean isCorrect = false;
}