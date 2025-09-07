package com.efe.examSimulator.exam.submission.admin.dto;

import com.efe.examSimulator.exam.submission.admin.model.Admin;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminResponse {
    private String message;
    private List<Admin> admins;
}