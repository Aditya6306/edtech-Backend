package com.learnify_backend.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import com.learnify_backend.dto.CourseProgressDto;

import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.CourseProgress;
import com.learnify_backend.entity.Section;
import com.learnify_backend.entity.SubSection;
import com.learnify_backend.entity.User;

import com.learnify_backend.repository.CourseRepository;
import com.learnify_backend.repository.CourseProgressRepository;
import com.learnify_backend.repository.SubSectionRepository;
import com.learnify_backend.repository.UserRepository;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.service.CourseProgressService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CourseProgressServiceImpl
        implements CourseProgressService {

    private final CourseProgressRepository
            courseProgressRepository;

    private final CourseRepository
            courseRepository;

    private final SubSectionRepository
            subSectionRepository;

    private final UserRepository
            userRepository;


    // =====================================================
    // 1. MARK LECTURE AS COMPLETED
    // =====================================================

    @Override
    @Transactional
    public CourseProgressDto markLectureCompleted(
            Long courseId,
            Long lectureId) {

        validateId(courseId, "Course");

        validateId(lectureId, "Lecture");

        // Identify authenticated student

        User student = getCurrentStudent();

        // Lock course to serialize progress updates

        Course course = findCourseForUpdate(courseId);

        // Validate student enrollment

        validateCourseAccess(
                student,
                course
        );

        // Find lecture and verify course ownership

        SubSection lecture = findLectureInCourse(
                lectureId,
                courseId
        );

        // Retrieve existing progress or create new progress

        CourseProgress progress =
                courseProgressRepository
                        .findByUser_IdAndCourse_Id(
                                student.getId(),
                                courseId
                        )
                        .orElseGet(() ->
                                createProgress(
                                        student,
                                        course
                                )
                        );

        if (progress.getCompletedVideos() == null) {

            progress.setCompletedVideos(
                    new ArrayList<>()
            );
        }

        // Prevent duplicate lecture completion

        boolean alreadyCompleted =
                progress.getCompletedVideos()
                        .stream()
                        .anyMatch(video ->
                                Objects.equals(
                                        video.getId(),
                                        lectureId
                                )
                        );

        if (!alreadyCompleted) {

            progress.getCompletedVideos()
                    .add(lecture);

            courseProgressRepository.save(progress);
        }

        return mapToProgressDto(
                course,
                progress
        );
    }


    // =====================================================
    // 2. MARK LECTURE AS INCOMPLETE
    // =====================================================

    @Override
    @Transactional
    public CourseProgressDto markLectureIncomplete(
            Long courseId,
            Long lectureId) {

        validateId(courseId, "Course");

        validateId(lectureId, "Lecture");

        User student = getCurrentStudent();

        Course course = findCourseForUpdate(courseId);

        validateCourseAccess(
                student,
                course
        );

        // Verify lecture belongs to this course

        findLectureInCourse(
                lectureId,
                courseId
        );

        CourseProgress progress =
                courseProgressRepository
                        .findByUser_IdAndCourse_Id(
                                student.getId(),
                                courseId
                        )
                        .orElse(null);

        // No progress record means zero completion

        if (progress == null) {

            return mapToProgressDto(
                    course,
                    null
            );
        }

        if (progress.getCompletedVideos() != null) {

            progress.getCompletedVideos()
                    .removeIf(video ->
                            Objects.equals(
                                    video.getId(),
                                    lectureId
                            )
                    );

            courseProgressRepository.save(progress);
        }

        return mapToProgressDto(
                course,
                progress
        );
    }


    // =====================================================
    // 3. GET COURSE PROGRESS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public CourseProgressDto getCourseProgress(
            Long courseId) {

        validateId(courseId, "Course");

        User student = getCurrentStudent();

        Course course = courseRepository
                .findById(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found"
                        )
                );

        validateCourseAccess(
                student,
                course
        );

        CourseProgress progress =
                courseProgressRepository
                        .findByUser_IdAndCourse_Id(
                                student.getId(),
                                courseId
                        )
                        .orElse(null);

        return mapToProgressDto(
                course,
                progress
        );
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================


    // -----------------------------------------------------
    // Create initial course progress
    // -----------------------------------------------------

    private CourseProgress createProgress(
            User student,
            Course course) {

        CourseProgress progress =
                new CourseProgress();

        progress.setUser(student);

        progress.setCourse(course);

        progress.setCompletedVideos(
                new ArrayList<>()
        );

        return progress;
    }


    // -----------------------------------------------------
    // Find and lock course
    // -----------------------------------------------------

    private Course findCourseForUpdate(
            Long courseId) {

        return courseRepository
                .findByIdForUpdate(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found"
                        )
                );
    }


    // -----------------------------------------------------
    // Validate enrollment and course availability
    // -----------------------------------------------------

    private void validateCourseAccess(
            User student,
            Course course) {

        if (!"Published".equals(course.getStatus())) {

            throw new BadRequestException(
                    "This course is currently unavailable"
            );
        }

        boolean enrolled =
                courseRepository
                        .existsByIdAndStudentsEnrolled_Id(
                                course.getId(),
                                student.getId()
                        );

        if (!enrolled) {

            throw new AccessDeniedException(
                    "You must enroll in this course first"
            );
        }
    }


    // -----------------------------------------------------
    // Find lecture and validate its course
    // -----------------------------------------------------

    private SubSection findLectureInCourse(
            Long lectureId,
            Long courseId) {

        SubSection lecture =
                subSectionRepository
                        .findById(lectureId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Lecture not found"
                                )
                        );

        if (lecture.getSection() == null ||
                lecture.getSection().getCourse() == null ||
                !Objects.equals(
                        lecture.getSection()
                                .getCourse()
                                .getId(),
                        courseId
                )) {

            throw new BadRequestException(
                    "This lecture does not belong to the specified course"
            );
        }

        return lecture;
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
                    "Only students can access course progress"
            );
        }

        User student = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated student not found"
                        )
                );

        if (student.getRole() == null ||
                !"STUDENT".equals(
                        student.getRole().getRoleName()
                )) {

            throw new AccessDeniedException(
                    "Only students can access course progress"
            );
        }

        return student;
    }


    // -----------------------------------------------------
    // Get all current lecture IDs in a course
    // -----------------------------------------------------

    private Set<Long> getCourseLectureIds(
            Course course) {

        Set<Long> lectureIds = new HashSet<>();

        if (course.getSections() != null) {

            for (Section section :
                    course.getSections()) {

                if (section.getSubSections() != null) {

                    for (SubSection lecture :
                            section.getSubSections()) {

                        lectureIds.add(
                                lecture.getId()
                        );
                    }
                }
            }
        }

        return lectureIds;
    }


    // -----------------------------------------------------
    // Calculate and map course progress
    // -----------------------------------------------------

    private CourseProgressDto mapToProgressDto(
            Course course,
            CourseProgress progress) {

        Set<Long> courseLectureIds =
                getCourseLectureIds(course);

        int totalLectures =
                courseLectureIds.size();

        List<Long> completedLectureIds =
                new ArrayList<>();

        if (progress != null &&
                progress.getCompletedVideos() != null) {

            completedLectureIds =
                    progress.getCompletedVideos()
                            .stream()
                            .map(SubSection::getId)
                            .filter(courseLectureIds::contains)
                            .distinct()
                            .sorted()
                            .toList();
        }

        int completedLectures =
                completedLectureIds.size();

        double progressPercentage = 0.0;

        if (totalLectures > 0) {

            progressPercentage =
                    ((double) completedLectures
                            / totalLectures) * 100;

            // Round to two decimal places

            progressPercentage =
                    Math.round(
                            progressPercentage * 100.0
                    ) / 100.0;
        }

        boolean courseCompleted =
                totalLectures > 0 &&
                completedLectures == totalLectures;

        CourseProgressDto dto =
                new CourseProgressDto();

        dto.setCourseId(
                course.getId()
        );

        dto.setTotalLectures(
                totalLectures
        );

        dto.setCompletedLectures(
                completedLectures
        );

        dto.setProgressPercentage(
                progressPercentage
        );

        dto.setCourseCompleted(
                courseCompleted
        );

        dto.setCompletedLectureIds(
                completedLectureIds
        );

        return dto;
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
}