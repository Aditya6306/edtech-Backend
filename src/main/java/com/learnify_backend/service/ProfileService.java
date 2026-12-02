package com.learnify_backend.service;

import org.springframework.web.multipart.MultipartFile;

import com.learnify_backend.dto.UserDto;
import com.learnify_backend.dto.UpdateProfileRequestDto;

public interface ProfileService {

    UserDto getUserDetails();

    UserDto updateProfile(
            UpdateProfileRequestDto dto
    );

    UserDto updateDisplayPicture(
            MultipartFile displayPicture
    );
}