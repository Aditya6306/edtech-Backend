package com.learnify_backend.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProfileDetailsDto {

    private String gender;

    private LocalDate dateOfBirth;

    private String contactNumber;

    private String about;
}