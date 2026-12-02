package com.learnify_backend.entity;

import jakarta.persistence.*;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "course_progress",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_progress_user_course",
            columnNames = {
                "user_id",
                "course_id"
            }
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseProgress {

    @Id
    @GeneratedValue(
        strategy = GenerationType.IDENTITY
    )
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "user_id",
        nullable = false
    )
    private User user;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "course_id",
        nullable = false
    )
    private Course course;


    @ManyToMany
    @JoinTable(
        name = "course_progress_completed_videos",

        joinColumns = @JoinColumn(
            name = "course_progress_id"
        ),

        inverseJoinColumns = @JoinColumn(
            name = "sub_section_id"
        ),

        uniqueConstraints = {
            @UniqueConstraint(
                name = "uk_progress_completed_video",
                columnNames = {
                    "course_progress_id",
                    "sub_section_id"
                }
            )
        }
    )
    @Builder.Default
    private List<SubSection> completedVideos =
            new ArrayList<>();
}