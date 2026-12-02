
package com.learnify_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.learnify_backend.dto.JwtAuthResponse;
import com.learnify_backend.dto.LoginDto;
import com.learnify_backend.dto.OtpDto;
import com.learnify_backend.dto.RegisterDto;
import com.learnify_backend.dto.ChangePasswordDto;
import com.learnify_backend.service.AuthService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

        private final AuthService authService;

        // Register user

        @PostMapping("/register")
        public ResponseEntity<String> register(
                        @Valid @RequestBody RegisterDto dto) {

                return new ResponseEntity<>(
                                authService.register(dto),
                                HttpStatus.CREATED);
        }

        // Login user

        @PostMapping("/login")
        public ResponseEntity<JwtAuthResponse> login(
                        @Valid @RequestBody LoginDto dto) {

                return ResponseEntity.ok(
                                authService.login(dto));
        }

        // Send OTP

        @PostMapping("/send-otp")
        public ResponseEntity<String> sendOtp(
                        @Valid @RequestBody OtpDto dto) {

                authService.sendOtp(dto.getEmail());

                return ResponseEntity.ok(
                                "OTP sent successfully");
        }

        @PutMapping("/changePassword")
        public ResponseEntity<String> changePassword(

                        @Valid @RequestBody ChangePasswordDto dto) {

                return ResponseEntity.ok(
                                authService.changePassword(dto));
        }
}
