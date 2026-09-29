
package com.learnify_backend.service;
import java.util.*;
import com.learnify_backend.dto.CourseResponseDto;
import com.learnify_backend.dto.UserDashBoardDto;

public interface UserService {
    UserDashBoardDto getInstructorDetails();

    // List<InstructorDashboardResponseDto> getInstructorDashboard();
}
