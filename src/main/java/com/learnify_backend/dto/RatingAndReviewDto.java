package com.learnify_backend.dto;

import lombok.*;
import lombok.Getter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RatingAndReviewDto {

    private Long id;

    private int rating;

    private String review;

    private ReviewerDto user;
}