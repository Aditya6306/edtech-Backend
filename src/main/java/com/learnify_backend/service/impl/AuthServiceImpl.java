
package com.learnify_backend.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learnify_backend.dto.JwtAuthResponse;
import com.learnify_backend.dto.LoginDto;
import com.learnify_backend.dto.RegisterDto;
import com.learnify_backend.dto.UserDto;

import com.learnify_backend.entity.OTP;
import com.learnify_backend.entity.Role;
import com.learnify_backend.entity.User;

import com.learnify_backend.repository.OtpRepository;
import com.learnify_backend.repository.RoleRepository;
import com.learnify_backend.repository.UserRepository;

import com.learnify_backend.security.JwtTokenProvider;

import com.learnify_backend.service.AuthService;
import com.learnify_backend.service.EmailService;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ConflictException;
import com.learnify_backend.dto.ChangePasswordDto;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.authentication.AnonymousAuthenticationToken;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.utils.OtpUtil;
import com.learnify_backend.utils.UserMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

        private final UserRepository userRepository;

        private final OtpRepository otpRepository;

        private final PasswordEncoder passwordEncoder;

        private final RoleRepository roleRepository;

        private final AuthenticationManager authenticationManager;

        private final JwtTokenProvider jwtTokenProvider;

        private final UserMapper userMapper;

        private final EmailService emailService;

        private static final Set<String> ALLOWED_ROLES = Set.of("STUDENT", "INSTRUCTOR");

        // =====================================================
        // 1. REGISTER USER
        // =====================================================

        @Override
        @Transactional
        public String register(RegisterDto dto) {

                String email = dto.getEmail();

                // Validate password matching

                if (!dto.getPassword().equals(
                                dto.getConfirmPassword())) {

                        throw new BadRequestException(
                                        "Password and confirm password do not match");
                }

                // Validate BCrypt password byte-length limit

                if (dto.getPassword()
                                .getBytes(StandardCharsets.UTF_8).length > 72) {

                        throw new BadRequestException(
                                        "Password cannot exceed 72 UTF-8 bytes");
                }

                // Validate registration role

                String roleName = dto.getRole();

                if (roleName == null ||
                                !ALLOWED_ROLES.contains(roleName)) {

                        throw new BadRequestException(
                                        "Role must be STUDENT or INSTRUCTOR");
                }

                // Check duplicate email

                if (userRepository.existsByEmail(email)) {

                        throw new ConflictException(
                                        "An account with this email already exists");
                }

                // Find requested role

                Role role = roleRepository.findByRoleName(roleName);

                if (role == null) {

                        throw new IllegalStateException(
                                        "Required registration role is not configured");
                }

                // Find OTP

                OTP otpObj = otpRepository.findByEmail(email);

                if (otpObj == null) {

                        throw new BadRequestException(
                                        "Please request an OTP first");
                }

                // Validate OTP expiration

                if (otpObj.isExpired()) {

                        throw new BadRequestException(
                                        "OTP has expired. Please request a new OTP");
                }

                // Validate OTP

                if (!otpObj.getOtp().equals(dto.getOtp())) {

                        throw new BadRequestException(
                                        "Invalid OTP");
                }

                // Create new user

                User user = new User();

                user.setFirstName(
                                dto.getFirstName().trim());

                user.setLastName(
                                dto.getLastName().trim());

                user.setEmail(email);

                user.setPassword(
                                passwordEncoder.encode(
                                                dto.getPassword()));

                user.setRole(role);

                // Set default profile picture

                user.setImage(
                                "https://api.dicebear.com/5.x/initials/svg?seed="
                                                + dto.getFirstName().trim());

                // Save user

                userRepository.save(user);

                // Consume OTP after successful registration

                otpRepository.delete(otpObj);

                return "User created successfully";
        }

        // =====================================================
        // 2. LOGIN USER
        // =====================================================

        @Override
        @Transactional(readOnly = true)
        public JwtAuthResponse login(LoginDto dto) {

                // Authenticate email and password

                Authentication authentication = authenticationManager.authenticate(

                                new UsernamePasswordAuthenticationToken(
                                                dto.getEmail(),
                                                dto.getPassword()));

                // Retrieve authenticated user

                User user = userRepository
                                .findByEmail(authentication.getName())
                                .orElseThrow(() -> new BadCredentialsException(
                                                "Invalid email or password"));

                // Generate JWT

                String token = jwtTokenProvider.generateToken(
                                authentication);

                // Map complete user details

                UserDto userDto = userMapper.toUserDto(user);

                // Prepare authentication response

                JwtAuthResponse response = new JwtAuthResponse();

                response.setUser(userDto);

                response.setAccessToken(token);

                return response;
        }

        // =====================================================
        // 3. SEND OTP
        // =====================================================

        @Override
        @Transactional
        public void sendOtp(String email) {

                // Prevent OTP requests for existing accounts

                if (userRepository.existsByEmail(email)) {

                        throw new ConflictException(
                                        "An account with this email already exists");
                }

                // Remove previous OTP

                otpRepository.deleteByEmail(email);

                // Generate new OTP

                String otp = OtpUtil.generateOtp();

                // Create OTP entity

                OTP otpEntity = new OTP();

                otpEntity.setEmail(email);

                otpEntity.setOtp(otp);

                // Save OTP

                otpRepository.save(otpEntity);

                // Send OTP through email

                emailService.sendOtp(email, otp);
        }

        @Override
        @Transactional
        public String changePassword(ChangePasswordDto dto) {

                // Get authenticated user

                Authentication authentication = SecurityContextHolder.getContext()
                                .getAuthentication();

                if (authentication == null ||
                                !authentication.isAuthenticated() ||
                                authentication instanceof AnonymousAuthenticationToken) {

                        throw new AuthenticationCredentialsNotFoundException(
                                        "Please login to continue");
                }

                // Retrieve current user from database

                String email = authentication.getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "User account not found"));

                // Verify old password

                if (!passwordEncoder.matches(
                                dto.getOldPassword(),
                                user.getPassword())) {

                        throw new BadRequestException(
                                        "Old password is incorrect");
                }

                // Check password confirmation

                if (!dto.getNewPassword().equals(
                                dto.getConfirmPassword())) {

                        throw new BadRequestException(
                                        "New password and confirm password do not match");
                }

                // Validate BCrypt byte-length limit

                if (dto.getNewPassword()
                                .getBytes(StandardCharsets.UTF_8).length > 72) {

                        throw new BadRequestException(
                                        "Password cannot exceed 72 UTF-8 bytes");
                }

                // Prevent reuse of current password

                if (passwordEncoder.matches(
                                dto.getNewPassword(),
                                user.getPassword())) {

                        throw new BadRequestException(
                                        "New password must be different from old password");
                }

                // Encode new password

                String encodedPassword = passwordEncoder.encode(
                                dto.getNewPassword());

                // Update password

                user.setPassword(encodedPassword);

                userRepository.save(user);

                return "Password changed successfully";
        }

}
