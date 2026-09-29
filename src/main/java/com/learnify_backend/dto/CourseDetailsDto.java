package com.learnify_backend.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetailsDto {

    private Long id;

    private String courseName;

    private String courseDescription;

    private String whatYouWillLearn;

    private Double price;

    private String thumbnail;

    private InstructorDto instructor;

    private List<SectionDto> courseContent;

    private List<RatingAndReviewDto> ratingAndReviews;

    private Double averageRating;

    private int reviewCount;

    private int studentsEnrolledCount;

    private String categoryName;

    private List<String> tag;

    private String status;

    private LocalDateTime createdAt;
}