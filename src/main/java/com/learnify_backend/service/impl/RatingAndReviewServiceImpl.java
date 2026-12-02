package com.learnify_backend.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import com.learnify_backend.dto.RatingAndReviewDto;
import com.learnify_backend.dto.ReviewRequestDto;
import com.learnify_backend.dto.ReviewerDto;

import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.User;
import com.learnify_backend.entity.RatingAndReview;

import com.learnify_backend.repository.CourseRepository;
import com.learnify_backend.repository.UserRepository;
import com.learnify_backend.repository.RatingAndReviewRepository;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ConflictException;
import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.service.RatingAndReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RatingAndReviewServiceImpl
        implements RatingAndReviewService {

    private final RatingAndReviewRepository reviewRepository;

    private final CourseRepository courseRepository;

    private final UserRepository userRepository;


    // ==========================================
    // 1. CREATE REVIEW
    // ==========================================

    @Override
    @Transactional
    public RatingAndReviewDto createReview(
            Long courseId,
            ReviewRequestDto request) {

        User student = getCurrentStudent();

        Course course = findCourseForUpdate(courseId);

        validateEnrollment(student, course);

        boolean alreadyReviewed =
                reviewRepository
                        .existsByUser_IdAndCourse_Id(
                                student.getId(),
                                courseId
                        );

        if (alreadyReviewed) {
            throw new ConflictException(
                    "You have already reviewed this course"
            );
        }

        RatingAndReview review = new RatingAndReview();

        review.setUser(student);
        review.setCourse(course);
        review.setRating(request.getRating());
        review.setReview(request.getReview().trim());

        RatingAndReview savedReview =
                reviewRepository.save(review);

        return mapToDto(savedReview);
    }


    // ==========================================
    // 2. UPDATE REVIEW
    // ==========================================

    @Override
    @Transactional
    public RatingAndReviewDto updateReview(
            Long courseId,
            ReviewRequestDto request) {

        User student = getCurrentStudent();

        Course course = findCourseForUpdate(courseId);

        validateEnrollment(student, course);

        RatingAndReview review =
                findStudentReview(
                        student.getId(),
                        courseId
                );

        review.setRating(request.getRating());

        review.setReview(request.getReview().trim());

        return mapToDto(
                reviewRepository.save(review)
        );
    }


    // ==========================================
    // 3. DELETE REVIEW
    // ==========================================

    @Override
    @Transactional
    public void deleteReview(Long courseId) {

        User student = getCurrentStudent();

        findCourseForUpdate(courseId);

        RatingAndReview review =
                findStudentReview(
                        student.getId(),
                        courseId
                );

        reviewRepository.delete(review);
    }


    // ==========================================
    // 4. GET MY REVIEW
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public RatingAndReviewDto getMyReview(
            Long courseId) {

        User student = getCurrentStudent();

        RatingAndReview review =
                findStudentReview(
                        student.getId(),
                        courseId
                );

        return mapToDto(review);
    }


    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Course findCourseForUpdate(Long courseId) {

        if (courseId == null || courseId <= 0) {
            throw new BadRequestException(
                    "A valid course ID is required"
            );
        }

        return courseRepository
                .findByIdForUpdate(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found"
                        )
                );
    }


    private void validateEnrollment(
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


    private RatingAndReview findStudentReview(
            Long userId,
            Long courseId) {

        return reviewRepository
                .findByUser_IdAndCourse_Id(
                        userId,
                        courseId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Review not found"
                        )
                );
    }


    private User getCurrentStudent() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof
                        AnonymousAuthenticationToken) {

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
                                "Student not found"
                        )
                );

        if (student.getRole() == null ||
                !"STUDENT".equals(
                        student.getRole().getRoleName()
                )) {

            throw new AccessDeniedException(
                    "Only students can access this resource"
            );
        }

        return student;
    }


    private RatingAndReviewDto mapToDto(
            RatingAndReview review) {

        User user = review.getUser();

        ReviewerDto reviewer = new ReviewerDto();

        reviewer.setId(user.getId());
        reviewer.setFirstName(user.getFirstName());
        reviewer.setLastName(user.getLastName());
        reviewer.setImage(user.getImage());

        RatingAndReviewDto dto =
                new RatingAndReviewDto();

        dto.setId(review.getId());
        dto.setRating(review.getRating());
        dto.setReview(review.getReview());
        dto.setUser(reviewer);

        return dto;
    }
}