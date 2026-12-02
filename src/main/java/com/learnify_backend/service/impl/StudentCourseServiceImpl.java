package com.learnify_backend.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import com.learnify_backend.dto.EnrolledCourseDto;

import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.CourseProgress;
import com.learnify_backend.entity.User;
import com.learnify_backend.entity.Section;
import com.learnify_backend.entity.SubSection;

import com.learnify_backend.repository.CourseRepository;
import com.learnify_backend.repository.CourseProgressRepository;
import com.learnify_backend.repository.UserRepository;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.service.StudentCourseService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class StudentCourseServiceImpl
        implements StudentCourseService {

    private final CourseRepository courseRepository;

    private final UserRepository userRepository;

    private final CourseProgressRepository
            courseProgressRepository;


    // =====================================================
    // 1. ENROLL STUDENT AFTER VERIFIED PAYMENT
    // =====================================================

    @Override
    @Transactional
    public void enrollStudent(
            Long studentId,
            Long courseId) {

        validateId(studentId, "Student");

        validateId(courseId, "Course");

        User student = userRepository
                .findById(studentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found"
                        )
                );

        validateStudentRole(student);

        Course course =
                findCourseForUpdate(courseId);

        validateCourseAvailability(course);

        addStudentToCourse(
                student,
                course
        );
    }


    // =====================================================
    // 2. ENROLL IN FREE COURSE
    // =====================================================

    @Override
    @Transactional
    public String enrollFreeCourse(Long courseId) {

        validateId(courseId, "Course");

        User student = getCurrentStudent();

        Course course =
                findCourseForUpdate(courseId);

        validateCourseAvailability(course);

        Double price = course.getPrice();

        if (price == null ||
                !Double.isFinite(price) ||
                price < 0) {

            throw new BadRequestException(
                    "Course has an invalid price"
            );
        }

        if (isStudentAlreadyEnrolled(
                student,
                course)) {

            return "You are already enrolled in this course";
        }

        if (price != 0.0) {

            throw new BadRequestException(
                    "This is a paid course. Please complete payment"
            );
        }

        addStudentToCourse(
                student,
                course
        );

        return "Successfully enrolled in the free course";
    }


    // =====================================================
    // 3. GET ENROLLED COURSES WITH PROGRESS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<EnrolledCourseDto> getEnrolledCourses() {

        User student = getCurrentStudent();

        // Fetch all enrolled courses

        List<Course> courses =
                courseRepository.findEnrolledCourses(
                        student.getId()
                );

        if (courses.isEmpty()) {

            return List.of();
        }

        // Fetch all progress records in one query

        List<CourseProgress> progressRecords =
                courseProgressRepository
                        .findAllProgressByUserId(
                                student.getId()
                        );

        // Store progress against course ID

        Map<Long, CourseProgress> progressMap =
                new HashMap<>();

        for (CourseProgress progress :
                progressRecords) {

            progressMap.put(
                    progress.getCourse().getId(),
                    progress
            );
        }

        // Convert courses into response DTOs

        return courses.stream()
                .map(course ->
                        mapToEnrolledCourseDto(
                                course,
                                progressMap.get(
                                        course.getId()
                                )
                        )
                )
                .toList();
    }


    // =====================================================
    // 4. CHECK ENROLLMENT STATUS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public boolean isEnrolled(Long courseId) {

        validateId(courseId, "Course");

        User student = getCurrentStudent();

        if (!courseRepository.existsById(courseId)) {

            throw new ResourceNotFoundException(
                    "Course not found"
            );
        }

        return courseRepository
                .existsByIdAndStudentsEnrolled_Id(
                        courseId,
                        student.getId()
                );
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================


    // -----------------------------------------------------
    // Find and lock course
    // -----------------------------------------------------

    private Course findCourseForUpdate(Long courseId) {

        return courseRepository
                .findByIdForUpdate(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                        + courseId
                        )
                );
    }


    // -----------------------------------------------------
    // Validate course availability
    // -----------------------------------------------------

    private void validateCourseAvailability(
            Course course) {

        if (!"Published".equals(course.getStatus())) {

            throw new BadRequestException(
                    "This course is not available for enrollment"
            );
        }
    }


    // -----------------------------------------------------
    // Validate student role
    // -----------------------------------------------------

    private void validateStudentRole(User student) {

        if (student.getRole() == null ||
                !"STUDENT".equals(
                        student.getRole().getRoleName()
                )) {

            throw new AccessDeniedException(
                    "Only students can enroll in courses"
            );
        }
    }


    // -----------------------------------------------------
    // Check existing enrollment
    // -----------------------------------------------------

    private boolean isStudentAlreadyEnrolled(
            User student,
            Course course) {

        if (course.getStudentsEnrolled() == null) {

            return false;
        }

        return course.getStudentsEnrolled()
                .stream()
                .anyMatch(enrolledStudent ->
                        Objects.equals(
                                enrolledStudent.getId(),
                                student.getId()
                        )
                );
    }


    // -----------------------------------------------------
    // Common enrollment logic
    // -----------------------------------------------------

    private void addStudentToCourse(
            User student,
            Course course) {

        if (isStudentAlreadyEnrolled(
                student,
                course)) {

            return;
        }

        if (course.getStudentsEnrolled() == null) {

            course.setStudentsEnrolled(
                    new ArrayList<>()
            );
        }

        course.getStudentsEnrolled()
                .add(student);

        courseRepository.save(course);
    }


    // -----------------------------------------------------
    // Get authenticated student
    // -----------------------------------------------------

    private User getCurrentStudent() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Please login to continue"
            );
        }

        boolean isStudent =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                "STUDENT".equals(
                                        authority.getAuthority()
                                )
                        );

        if (!isStudent) {

            throw new AccessDeniedException(
                    "Only students can access this resource"
            );
        }

        User student = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated student not found"
                        )
                );

        validateStudentRole(student);

        return student;
    }


    // -----------------------------------------------------
    // Validate resource ID
    // -----------------------------------------------------

    private void validateId(
            Long id,
            String resource) {

        if (id == null || id <= 0) {

            throw new BadRequestException(
                    "A valid "
                            + resource
                            + " ID is required"
            );
        }
    }


    // -----------------------------------------------------
    // Convert course into DTO with progress
    // -----------------------------------------------------

    private EnrolledCourseDto mapToEnrolledCourseDto(
            Course course,
            CourseProgress progress) {

        EnrolledCourseDto dto =
                new EnrolledCourseDto();

        dto.setId(course.getId());

        dto.setCourseName(
                course.getCourseName()
        );

        dto.setCourseDescription(
                course.getCourseDescription()
        );

        dto.setThumbnail(
                course.getThumbnail()
        );

        dto.setStatus(
                course.getStatus()
        );

        // Instructor information

        if (course.getInstructor() != null) {

            User instructor =
                    course.getInstructor();

            dto.setInstructorName(
                    instructor.getFirstName()
                            + " "
                            + instructor.getLastName()
            );
        }

        // Collect all current lecture IDs

        Set<Long> lectureIds =
                new HashSet<>();

        int totalDuration = 0;

        if (course.getSections() != null) {

            for (Section section :
                    course.getSections()) {

                if (section.getSubSections() != null) {

                    for (SubSection lecture :
                            section.getSubSections()) {

                        if (lectureIds.add(
                                lecture.getId())) {

                            totalDuration +=
                                    lecture.getDuration();
                        }
                    }
                }
            }
        }

        int totalLectures =
                lectureIds.size();

        // Calculate completed lectures

        int completedLectures = 0;

        if (progress != null &&
                progress.getCompletedVideos() != null) {

            completedLectures = (int)
                    progress.getCompletedVideos()
                            .stream()
                            .map(SubSection::getId)
                            .filter(lectureIds::contains)
                            .distinct()
                            .count();
        }

        // Calculate progress percentage

        double progressPercentage = 0.0;

        if (totalLectures > 0) {

            progressPercentage =
                    ((double) completedLectures
                            / totalLectures) * 100;

            progressPercentage =
                    Math.round(
                            progressPercentage * 100.0
                    ) / 100.0;
        }

        boolean courseCompleted =
                totalLectures > 0 &&
                completedLectures == totalLectures;

        // Set calculated values

        dto.setTotalLectures(totalLectures);

        dto.setTotalDuration(totalDuration);

        dto.setCompletedLectures(completedLectures);

        dto.setProgressPercentage(progressPercentage);

        dto.setCourseCompleted(courseCompleted);

        return dto;
    }
}