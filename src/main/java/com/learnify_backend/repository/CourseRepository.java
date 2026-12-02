package com.learnify_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.learnify_backend.entity.Course;

public interface CourseRepository
        extends JpaRepository<Course, Long> {

    List<Course> findByCategory_Id(Long categoryId);

    List<Course> findByInstructorId(Long instructorId);

    List<Course> findByCategoryId(Long categoryId);

    List<Course> findByStatus(String status);

    List<Course> findByCategoryIdAndStatus(
            Long categoryId,
            String status
    );

    // Get all courses in which a student is enrolled

    @Query("""
            SELECT DISTINCT c
            FROM Course c
            JOIN c.studentsEnrolled s
            WHERE s.id = :studentId
            ORDER BY c.createdAt DESC
            """)
    List<Course> findEnrolledCourses(
            @Param("studentId") Long studentId
    );

    // Check whether student is already enrolled

    boolean existsByIdAndStudentsEnrolled_Id(
            Long courseId,
            Long studentId
    );

    // Lock course during enrollment to prevent
    // concurrent enrollment operations

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c FROM Course c
            WHERE c.id = :courseId
            """)
    Optional<Course> findByIdForUpdate(
            @Param("courseId") Long courseId
    );
}