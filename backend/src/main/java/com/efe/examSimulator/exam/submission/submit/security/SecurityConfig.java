package com.efe.examSimulator.exam.submission.submit.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for Postman testing
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/*/submit", "/*/submit/**").permitAll() // Allow exam endpoints
                        .anyRequest().authenticated()                    // Secure other endpoints
                )
                .httpBasic(Customizer.withDefaults()); // modern replacement for httpBasic()

        return http.build();
    }
}
