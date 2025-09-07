package com.efe.examSimulator.exam.submission.admin.service;

import com.efe.examSimulator.exam.submission.admin.dto.*;
import com.efe.examSimulator.exam.submission.admin.model.Admin;
import com.efe.examSimulator.exam.submission.admin.repository.AdminRepository;
import com.efe.examSimulator.exam.submission.admin.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ApiResponse registerAdmin(AdminRegisterRequest request) {
        if (adminRepository.findByUsername(request.getUsername()).isPresent()) {
            return new ApiResponse("Username already registered");
        }

        if (adminRepository.findByEmail(request.getEmail()).isPresent()) {
            return new ApiResponse("Email already registered");
        }

        Admin admin = Admin.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(Admin.Role.SuperAdmin)
                .build();

        adminRepository.save(admin);

        return new ApiResponse("Registration successful");
    }

    JwtUtil jwtUtil = new JwtUtil();

    public AdminLoginResponse login(AdminLoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.getUsername())
                .orElse(null);
        if (admin == null) {
            return new AdminLoginResponse("Invalid username or password", null);
        }
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            return new AdminLoginResponse("Invalid username or password", null);
        }

        String token = jwtUtil.generateToken(admin.getUsername());

        return new AdminLoginResponse("Login successful", token);
    }

    public AdminResponse getAll() {
        List<Admin> admins = adminRepository.findAll();
        if (admins.isEmpty()) {
            return new AdminResponse("No Admins Registered", null);
        }
        return new AdminResponse("Fetched successfully", admins);
    }
}