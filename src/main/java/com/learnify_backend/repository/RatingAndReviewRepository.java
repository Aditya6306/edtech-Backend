package com.learnify_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learnify_backend.entity.RatingAndReview;

public interface RatingAndReviewRepository
        extends JpaRepository<RatingAndReview, Long> {

    Optional<RatingAndReview> findByUser_IdAndCourse_Id(
            Long userId,
            Long courseId
    );

    boolean existsByUser_IdAndCourse_Id(
            Long userId,
            Long courseId
    );
}