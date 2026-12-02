package com.learnify_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.learnify_backend.dto.RatingAndReviewDto;
import com.learnify_backend.dto.ReviewRequestDto;

import com.learnify_backend.service.RatingAndReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('STUDENT')")
public class RatingAndReviewController {

    private final RatingAndReviewService reviewService;


    // 1. Create review

    @PostMapping("/{courseId}")
    public ResponseEntity<RatingAndReviewDto> createReview(

            @PathVariable Long courseId,

            @Valid @RequestBody ReviewRequestDto request) {

        RatingAndReviewDto response =
                reviewService.createReview(
                        courseId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // 2. Update review

    @PutMapping("/{courseId}")
    public ResponseEntity<RatingAndReviewDto> updateReview(

            @PathVariable Long courseId,

            @Valid @RequestBody ReviewRequestDto request) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        reviewService.updateReview(
                                courseId,
                                request
                        )
                );
    }


    // 3. Delete review

    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> deleteReview(

            @PathVariable Long courseId) {

        reviewService.deleteReview(courseId);

        return ResponseEntity.noContent().build();
    }


    // 4. Get my review

    @GetMapping("/{courseId}/my-review")
    public ResponseEntity<RatingAndReviewDto> getMyReview(

            @PathVariable Long courseId) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        reviewService.getMyReview(courseId)
                );
    }
}