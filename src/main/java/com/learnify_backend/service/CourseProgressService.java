package com.learnify_backend.service;

import com.learnify_backend.dto.CourseProgressDto;

public interface CourseProgressService {

    CourseProgressDto markLectureCompleted(
            Long courseId,
            Long lectureId
    );

    CourseProgressDto markLectureIncomplete(
            Long courseId,
            Long lectureId
    );

    CourseProgressDto getCourseProgress(
            Long courseId
    );
}
