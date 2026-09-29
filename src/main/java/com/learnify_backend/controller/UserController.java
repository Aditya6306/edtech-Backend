package com.learnify_backend.controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.learnify_backend.dto.UserDashBoardDto;
import com.learnify_backend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor 
public class UserController {
    private final UserService userService;

    @GetMapping("/instructorDetails")
    public ResponseEntity<UserDashBoardDto> getInstructorDetails() {
        
        UserDashBoardDto instructorDetails = userService.getInstructorDetails();
        return new ResponseEntity<>(instructorDetails, HttpStatus.OK);
    }
}
