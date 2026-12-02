package com.learnify_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.learnify_backend.dto.CourseProgressDto;

import com.learnify_backend.service.CourseProgressService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/student/progress")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('STUDENT')")
public class CourseProgressController {

    private final CourseProgressService
            courseProgressService;


    // =====================================================
    // 1. MARK LECTURE AS COMPLETED
    // =====================================================

    @PutMapping("/{courseId}/lecture/{lectureId}/complete")
    public ResponseEntity<CourseProgressDto>
            markLectureCompleted(

                    @PathVariable Long courseId,

                    @PathVariable Long lectureId) {

        CourseProgressDto response =
                courseProgressService
                        .markLectureCompleted(
                                courseId,
                                lectureId
                        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // =====================================================
    // 2. MARK LECTURE AS INCOMPLETE
    // =====================================================

    @PutMapping("/{courseId}/lecture/{lectureId}/incomplete")
    public ResponseEntity<CourseProgressDto>
            markLectureIncomplete(

                    @PathVariable Long courseId,

                    @PathVariable Long lectureId) {

        CourseProgressDto response =
                courseProgressService
                        .markLectureIncomplete(
                                courseId,
                                lectureId
                        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // =====================================================
    // 3. GET COURSE PROGRESS
    // =====================================================

    @GetMapping("/{courseId}")
    public ResponseEntity<CourseProgressDto>
            getCourseProgress(

                    @PathVariable Long courseId) {

        CourseProgressDto response =
                courseProgressService
                        .getCourseProgress(
                                courseId
                        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}