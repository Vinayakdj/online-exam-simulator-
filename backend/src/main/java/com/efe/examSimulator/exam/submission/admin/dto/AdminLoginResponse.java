package com.efe.examSimulator.exam.submission.admin.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AdminLoginResponse {
    private String message;
    private String token;

    public AdminLoginResponse(String message, String token) {
        this.message = message;
        this.token = token;
    }
}