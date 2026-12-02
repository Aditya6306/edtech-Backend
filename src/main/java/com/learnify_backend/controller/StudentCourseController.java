package com.learnify_backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.learnify_backend.dto.EnrolledCourseDto;

import com.learnify_backend.service.StudentCourseService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('STUDENT')")
public class StudentCourseController {

    private final StudentCourseService studentCourseService;


    // =====================================================
    // 1. ENROLL IN FREE COURSE
    // =====================================================

    @PostMapping("/enrollFreeCourse/{courseId}")
    public ResponseEntity<Map<String, Object>>
            enrollFreeCourse(

                    @PathVariable Long courseId) {

        String message =
                studentCourseService.enrollFreeCourse(
                        courseId
                );

        Map<String, Object> response = Map.of(
                "success", true,
                "courseId", courseId,
                "message", message
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // =====================================================
    // 2. GET ALL ENROLLED COURSES
    // =====================================================

    @GetMapping("/enrolledCourses")
    public ResponseEntity<List<EnrolledCourseDto>>
            getEnrolledCourses() {

        List<EnrolledCourseDto> courses =
                studentCourseService.getEnrolledCourses();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(courses);
    }


    // =====================================================
    // 3. CHECK COURSE ENROLLMENT STATUS
    // =====================================================

    @GetMapping("/isEnrolled/{courseId}")
    public ResponseEntity<Map<String, Object>>
            checkEnrollment(

                    @PathVariable Long courseId) {

        boolean enrolled =
                studentCourseService.isEnrolled(courseId);

        Map<String, Object> response = Map.of(
                "courseId", courseId,
                "enrolled", enrolled
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}