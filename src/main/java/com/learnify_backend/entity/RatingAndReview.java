package com.learnify_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "rating_and_reviews",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_review_user_course",
            columnNames = {"user_id", "course_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RatingAndReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = 2000)
    private String review;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}