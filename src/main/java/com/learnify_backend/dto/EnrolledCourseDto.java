package com.learnify_backend.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EnrolledCourseDto {

    private Long id;

    private String courseName;

    private String courseDescription;

    private String thumbnail;

    private String instructorName;

    private String status;

    private int totalLectures;

    private int totalDuration;

    // Course progress information

    private int completedLectures;

    private double progressPercentage;

    private boolean courseCompleted;
}