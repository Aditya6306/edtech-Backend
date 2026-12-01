package com.learnify_backend.dto;

import org.springframework.web.multipart.MultipartFile;

import com.learnify_backend.validation.OnCreate;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseRequestDto {

    private Long id;

    @NotBlank(
        message = "Course title is required",
        groups = OnCreate.class
    )
    @Size(
        min = 3,
        max = 100,
        message = "Course title must contain 3 to 100 characters"
    )
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "Course title cannot contain only spaces"
    )
    private String courseName;

    @NotBlank(
        message = "Course description is required",
        groups = OnCreate.class
    )
    @Size(
        min = 10,
        max = 2000,
        message = "Course description must contain 10 to 2000 characters"
    )
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "Course description cannot contain only spaces"
    )
    private String courseDescription;

    @NotBlank(
        message = "Course benefits are required",
        groups = OnCreate.class
    )
    @Size(
        min = 10,
        max = 255,
        message = "Course benefits must contain 10 to 255 characters"
    )
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "Course benefits cannot contain only spaces"
    )
    private String whatYouWillLearn;

    private Long instructorId;

    @NotNull(
        message = "Course price is required",
        groups = OnCreate.class
    )
    @Positive(
        message = "Course price must be greater than zero"
    )
    @Digits(
        integer = 10,
        fraction = 2,
        message = "Price must have at most 10 integer digits and 2 decimal places"
    )
    private Double price;

    @NotNull(
        message = "Course category is required",
        groups = OnCreate.class
    )
    @Positive(
        message = "Category ID must be greater than zero"
    )
    private Long categoryId;

    @NotNull(
        message = "Course thumbnail is required",
        groups = OnCreate.class
    )
    private MultipartFile thumbnailImage;

    private String status;
}