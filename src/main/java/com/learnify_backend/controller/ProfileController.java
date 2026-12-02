
package com.learnify_backend.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.learnify_backend.dto.UserDto;
import com.learnify_backend.dto.UpdateProfileRequestDto;

import com.learnify_backend.service.ProfileService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;


    // Get authenticated user's profile

    @GetMapping("/getUserDetails")
    public ResponseEntity<UserDto> getUserDetails() {

        return ResponseEntity.ok(
                profileService.getUserDetails()
        );
    }


    // Update personal information

    @PutMapping("/updateProfile")
    public ResponseEntity<UserDto> updateProfile(

            @Valid
            @RequestBody
            UpdateProfileRequestDto dto) {

        return ResponseEntity.ok(
                profileService.updateProfile(dto)
        );
    }


    // Update profile picture

    @PutMapping(
        value = "/updateDisplayPicture",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<UserDto> updateDisplayPicture(

            @RequestParam("displayPicture")
            MultipartFile displayPicture) {

        return ResponseEntity.ok(
                profileService.updateDisplayPicture(
                        displayPicture
                )
        );
    }
}
