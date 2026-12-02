package com.learnify_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.learnify_backend.entity.CourseProgress;

public interface CourseProgressRepository
        extends JpaRepository<CourseProgress, Long> {

    Optional<CourseProgress> findByUser_IdAndCourse_Id(
            Long userId,
            Long courseId
    );

    @Query("""
            SELECT DISTINCT cp
            FROM CourseProgress cp
            JOIN FETCH cp.course
            LEFT JOIN FETCH cp.completedVideos
            WHERE cp.user.id = :userId
            """)
    List<CourseProgress> findAllProgressByUserId(
            @Param("userId") Long userId
    );
}