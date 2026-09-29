package com.learnify_backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserCourseDto {
    private String courseName;
    private int totalStudents;
    private Double totalAmount;
}
