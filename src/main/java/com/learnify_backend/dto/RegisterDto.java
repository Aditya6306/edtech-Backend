
package com.learnify_backend.dto;

import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegisterDto {

    @NotBlank(message = "First name is required")
    @Size(
        min = 2,
        max = 50,
        message = "First name must contain 2 to 50 characters"
    )
    private String firstName;


    @NotBlank(message = "Last name is required")
    @Size(
        min = 2,
        max = 50,
        message = "Last name must contain 2 to 50 characters"
    )
    private String lastName;


    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    @Size(
        max = 254,
        message = "Email address is too long"
    )
    private String email;


    @NotBlank(message = "Password is required")
    @Size(
        min = 8,
        max = 72,
        message = "Password must contain 8 to 72 characters"
    )
    private String password;


    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;


    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "STUDENT|INSTRUCTOR",
        message = "Role must be STUDENT or INSTRUCTOR"
    )
    private String role;


    @NotBlank(message = "OTP is required")
    @Pattern(
        regexp = "[0-9]{6}",
        message = "OTP must contain exactly 6 digits"
    )
    private String otp;
}
