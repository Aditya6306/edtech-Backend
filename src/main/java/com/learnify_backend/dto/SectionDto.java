package com.learnify_backend.dto;

import lombok.*;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.learnify_backend.validation.OnCreate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SectionDto {

    private Long id;

    @NotBlank(message = "Section name is required")
    @Size(
        min = 3,
        max = 100,
        message = "Section name must contain 3 to 100 characters"
    )
    private String sectionName;

    @NotNull(
        message = "Course ID is required",
        groups = OnCreate.class
    )
    @Positive(message = "Course ID must be greater than zero")
    private Long courseId;

    private List<SubSectionDto> subSections;
}