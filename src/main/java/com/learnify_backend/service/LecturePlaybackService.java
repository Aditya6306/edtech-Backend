package com.learnify_backend.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;

import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.SubSection;
import com.learnify_backend.entity.User;

import com.learnify_backend.repository.SubSectionRepository;
import com.learnify_backend.repository.UserRepository;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LecturePlaybackService {

    private final SubSectionRepository subSectionRepository;

    private final UserRepository userRepository;

    private final UploadToCloudinary uploadToCloudinary;


    // =====================================================
    // GET AUTHORIZED PLAYBACK URL
    // =====================================================

    @Transactional(readOnly = true)
    public String getPlaybackUrl(Long lectureId) {

        if (lectureId == null || lectureId <= 0) {

            throw new BadRequestException(
                    "A valid lecture ID is required"
            );
        }

        SubSection lecture = subSectionRepository
                .findById(lectureId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Lecture not found with ID: "
                                        + lectureId
                        )
                );

        Course course = lecture.getSection().getCourse();

        User currentUser = getCurrentUserOrNull();

        boolean courseOwner =
                isCourseOwner(course, currentUser);

        // Draft course is only accessible to its owner

        if (!"Published".equals(course.getStatus()) &&
                !courseOwner) {

            throw new ResourceNotFoundException(
                    "Lecture not found"
            );
        }

        // Check lecture access

        boolean accessAllowed =
                courseOwner ||
                lecture.isFreePreview() ||
                isStudentEnrolled(course, currentUser);

        if (!accessAllowed) {

            throw new AccessDeniedException(
                    "Please purchase this course to access the lecture"
            );
        }

        return generatePlaybackUrl(lecture);
    }


    // =====================================================
    // GENERATE TEMPORARY PLAYBACK URL
    // =====================================================

    private String generatePlaybackUrl(
            SubSection lecture) {

        String publicId = lecture.getVideoPublicId();

        String format = lecture.getVideoFormat();

        if (publicId != null &&
                !publicId.isBlank() &&
                format != null &&
                !format.isBlank()) {

            return uploadToCloudinary
                    .generateVideoAccessUrl(
                            publicId,
                            format
                    );
        }

        // Legacy public videos are temporarily supported

        if (lecture.getVideoUrl() != null &&
                !lecture.getVideoUrl().isBlank()) {

            return lecture.getVideoUrl();
        }

        throw new ResourceNotFoundException(
                "Lecture video is unavailable"
        );
    }


    // =====================================================
    // GET CURRENT USER
    // Returns null for guest users
    // =====================================================

    private User getCurrentUserOrNull() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            return null;
        }

        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );
    }


    // =====================================================
    // CHECK COURSE OWNERSHIP
    // =====================================================

    private boolean isCourseOwner(
            Course course,
            User currentUser) {

        return currentUser != null &&
                course.getInstructor() != null &&
                Objects.equals(
                        course.getInstructor().getId(),
                        currentUser.getId()
                );
    }


    // =====================================================
    // CHECK STUDENT ENROLLMENT
    // =====================================================

    private boolean isStudentEnrolled(
            Course course,
            User currentUser) {

        if (currentUser == null ||
                course.getStudentsEnrolled() == null) {

            return false;
        }

        return course.getStudentsEnrolled()
                .stream()
                .anyMatch(student ->
                        Objects.equals(
                                student.getId(),
                                currentUser.getId()
                        )
                );
    }
}