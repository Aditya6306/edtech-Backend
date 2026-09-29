package com.learnify_backend.service.impl;
import com.learnify_backend.service.UserService;
import java.util.*;
import lombok.RequiredArgsConstructor;

import com.learnify_backend.repository.UserRepository;
import com.learnify_backend.repository.CourseRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.learnify_backend.dto.CourseResponseDto;
import java.util.List;
import org.springframework.security.core.Authentication;
import com.learnify_backend.entity.Course;
import com.learnify_backend.dto.UserCourseDto;
import com.learnify_backend.dto.UserDashBoardDto;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override 
    public UserDashBoardDto getInstructorDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        long id = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Instructor not found"))
                .getId();

        List<Course> courses = courseRepository.findByInstructorId(id);

        Double totalAmount = (double)0;
        int totalStudents = 0;
        List<UserCourseDto> userCourseDtos = new ArrayList<>();
        for(Course course : courses) {
            totalAmount += course.getPrice() * course.getStudentsEnrolled().size();
            totalStudents += course.getStudentsEnrolled().size();
            UserCourseDto userCourseDto = new UserCourseDto();
            userCourseDto.setCourseName(course.getCourseName());
            userCourseDto.setTotalStudents((int)course.getStudentsEnrolled().size());
            userCourseDto.setTotalAmount(course.getPrice() * course.getStudentsEnrolled().size());
            userCourseDtos.add(userCourseDto);
        }
        UserDashBoardDto userDashBoardDto = new UserDashBoardDto();
        userDashBoardDto.setUserCourseDtos(userCourseDtos);
        userDashBoardDto.setTotalStudents((int)totalStudents);
        userDashBoardDto.setTotalAmount(totalAmount);

        return userDashBoardDto;
    }

}
