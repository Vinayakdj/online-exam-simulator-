package com.efe.examSimulator.exam.submission.admin.controller;

import com.efe.examSimulator.exam.submission.admin.dto.*;
import com.efe.examSimulator.exam.submission.admin.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody AdminRegisterRequest request) {
        ApiResponse response = adminService.registerAdmin(request);

        if (response.getMessage().equals("Username already registered") ||
                response.getMessage().equals("Email already registered")) {
            return ResponseEntity.status(400).body(response);
        }

        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AdminLoginResponse> login(@RequestBody AdminLoginRequest request) {
        AdminLoginResponse response = adminService.login(request);
        if (response.getMessage().equals("Invalid username or password")) {
            return ResponseEntity.status(400).body(response);
        }
        return ResponseEntity.status(200).body(response);
    }

    @GetMapping("/admins")
    public ResponseEntity<AdminResponse> getAllAdmins(){
        AdminResponse response = adminService.getAll();
        if (response.getMessage().equals("Fetched successfully")) {
            return ResponseEntity.status(200).body(response);
        }
        return ResponseEntity.status(400).body(response);
    }
}