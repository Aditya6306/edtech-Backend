package com.learnify_backend.service;

import java.util.List;

import com.learnify_backend.dto.EnrolledCourseDto;

public interface StudentCourseService {

    // Internal enrollment after verified payment

    void enrollStudent(
            Long studentId,
            Long courseId
    );

    // Enroll authenticated student in a free course

    String enrollFreeCourse(Long courseId);

    // Get all enrolled courses

    List<EnrolledCourseDto> getEnrolledCourses();

    // Check enrollment status

    boolean isEnrolled(Long courseId);
}