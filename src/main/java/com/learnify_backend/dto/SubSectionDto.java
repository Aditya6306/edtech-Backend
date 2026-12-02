package com.learnify_backend.dto;

import org.springframework.web.multipart.MultipartFile;

import com.learnify_backend.validation.OnCreate;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubSectionDto {

    private Long id;

    @NotBlank(
        message = "Lecture title is required",
        groups = OnCreate.class
    )
    @Size(
        min = 3,
        max = 100,
        message = "Lecture title must contain 3 to 100 characters"
    )
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "Lecture title cannot contain only spaces"
    )
    private String title;


    @NotBlank(
        message = "Lecture description is required",
        groups = OnCreate.class
    )
    @Size(
        min = 10,
        max = 255,
        message = "Lecture description must contain 10 to 255 characters"
    )
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "Lecture description cannot contain only spaces"
    )
    private String description;


    @NotNull(
        message = "Lecture video is required",
        groups = OnCreate.class
    )
    private MultipartFile video;


    @PositiveOrZero(
        message = "Duration cannot be negative"
    )
    private int duration;


    @PositiveOrZero(
        message = "Order index cannot be negative"
    )
    private int orderIndex;


    @NotNull(
        message = "Section ID is required",
        groups = OnCreate.class
    )
    @Positive(
        message = "Section ID must be greater than zero"
    )
    private Long sectionId;


    private String videoUrl;

    private Boolean freePreview;

    // Backend endpoint for requesting a temporary video URL

    private String playbackUrl;

    // Whether current user can access this lecture

    private Boolean accessible;
}