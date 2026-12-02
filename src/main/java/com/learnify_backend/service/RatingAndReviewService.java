package com.learnify_backend.service;

import com.learnify_backend.dto.RatingAndReviewDto;
import com.learnify_backend.dto.ReviewRequestDto;

public interface RatingAndReviewService {

    RatingAndReviewDto createReview(
            Long courseId,
            ReviewRequestDto request
    );

    RatingAndReviewDto updateReview(
            Long courseId,
            ReviewRequestDto request
    );

    void deleteReview(Long courseId);

    RatingAndReviewDto getMyReview(Long courseId);
}