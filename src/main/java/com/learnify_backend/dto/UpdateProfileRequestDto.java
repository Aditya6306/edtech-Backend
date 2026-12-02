
package com.learnify_backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequestDto {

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


    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;


    @Pattern(
        regexp = "Male|Female|Non-Binary|Prefer not to say|Other|",
        message = "Please select a valid gender"
    )
    private String gender;


    @Pattern(
        regexp = "^$|^\\+?[0-9]{10,15}$",
        message = "Please enter a valid contact number"
    )
    private String contactNumber;


    @Size(
        max = 1000,
        message = "About cannot exceed 1000 characters"
    )
    private String about;
}
