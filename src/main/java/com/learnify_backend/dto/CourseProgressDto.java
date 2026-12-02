package com.learnify_backend.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgressDto {

    private Long courseId;

    private int totalLectures;

    private int completedLectures;

    private double progressPercentage;

    private boolean courseCompleted;

    private List<Long> completedLectureIds;
}