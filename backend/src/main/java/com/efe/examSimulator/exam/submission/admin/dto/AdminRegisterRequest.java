package com.efe.examSimulator.exam.submission.admin.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminRegisterRequest {
    private String username;
    private String password;
    private String email;
}