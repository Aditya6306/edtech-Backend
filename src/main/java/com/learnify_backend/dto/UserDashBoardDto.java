package com.learnify_backend.dto;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDashBoardDto {
    private List<UserCourseDto> userCourseDtos;
    private int totalStudents;
    private Double totalAmount;
}
