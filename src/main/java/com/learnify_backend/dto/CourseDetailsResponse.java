package com.learnify_backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetailsResponse {

    private CourseDetailsDto courseDetails;

    private String totalDuration;
}