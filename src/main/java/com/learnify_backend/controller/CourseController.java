
package com.learnify_backend.controller;

import com.learnify_backend.dto.CourseRequestDto;
import com.learnify_backend.dto.CourseResponseDto;
import com.learnify_backend.dto.CourseDetailsResponse;
import com.learnify_backend.service.CourseService;
import com.learnify_backend.validation.OnCreate;

import jakarta.validation.groups.Default;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/course")
public class CourseController {

    private final CourseService courseService;


    // 1. Create a new course
    @PostMapping("/createCourse")
    public ResponseEntity<CourseResponseDto> createCourse(
            @Validated({Default.class, OnCreate.class})
            @ModelAttribute CourseRequestDto courseRequestDto) {

        CourseResponseDto createdCourse =
                courseService.createCourse(courseRequestDto);

        return new ResponseEntity<>(
                createdCourse,
                HttpStatus.CREATED
        );
    }


    // 2. Get all courses
    @GetMapping
    public ResponseEntity<List<CourseResponseDto>> getAllCourses() {

        List<CourseResponseDto> courses =
                courseService.getAllCourses();

        return new ResponseEntity<>(
                courses,
                HttpStatus.OK
        );
    }


    // 3. Get course by ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponseDto> getCourseById(
            @PathVariable Long id) {

        CourseResponseDto course =
                courseService.getCourseById(id);

        return new ResponseEntity<>(
                course,
                HttpStatus.OK
        );
    }


    // 4. Edit an existing course
    @PutMapping("/editCourse")
    public ResponseEntity<CourseResponseDto> editCourse(
            @Validated(Default.class)
            @ModelAttribute CourseRequestDto courseRequestDto) {

        CourseResponseDto updatedCourse =
                courseService.editCourse(courseRequestDto);

        return new ResponseEntity<>(
                updatedCourse,
                HttpStatus.OK
        );
    }


    // 5. Delete a course
    @DeleteMapping("/deleteCourse")
    public ResponseEntity<String> deleteCourse(
            @RequestBody CourseRequestDto courseRequestDto) {

        String response =
                courseService.deleteCourse(
                        courseRequestDto.getId()
                );

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }


    // 6. Get courses by category ID
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<CourseResponseDto>>
            getCoursesByCategoryId(
                    @PathVariable Long categoryId) {

        List<CourseResponseDto> courses =
                courseService.getCoursesByCategory(categoryId);

        return new ResponseEntity<>(
                courses,
                HttpStatus.OK
        );
    }


    // 7. Get courses of the authenticated instructor
    @GetMapping("/getInstructorCourses")
    public ResponseEntity<List<CourseResponseDto>>
            getCoursesByInstructorId() {

        List<CourseResponseDto> courses =
                courseService.getCoursesByInstructor();

        return new ResponseEntity<>(
                courses,
                HttpStatus.OK
        );
    }


    // 8. Get complete course details
    @GetMapping("/getCourseDetails/{courseId}")
    public ResponseEntity<CourseDetailsResponse> getCourseDetails(
            @PathVariable Long courseId) {

        CourseDetailsResponse response =
                courseService.getCourseDetails(courseId);

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }
}
