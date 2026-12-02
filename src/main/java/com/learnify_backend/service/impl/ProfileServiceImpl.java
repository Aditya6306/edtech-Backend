
package com.learnify_backend.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import javax.imageio.ImageIO;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.learnify_backend.dto.UserDto;
import com.learnify_backend.dto.UpdateProfileRequestDto;

import com.learnify_backend.entity.User;
import com.learnify_backend.entity.Profile;

import com.learnify_backend.repository.UserRepository;
import com.learnify_backend.repository.ProfileRepository;

import com.learnify_backend.service.ProfileService;
import com.learnify_backend.service.UploadToCloudinary;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.utils.UserMapper;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;

    private final ProfileRepository profileRepository;

    private final UploadToCloudinary uploadToCloudinary;

    private final UserMapper userMapper;


    private static final long MAX_IMAGE_SIZE =
            5L * 1024 * 1024;


    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of(
                    "image/jpeg",
                    "image/png",
                    "image/gif"
            );


    // =================================================
    // 1. GET CURRENT USER DETAILS
    // =================================================

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserDetails() {

        User user = getCurrentUser();

        return userMapper.toUserDto(user);
    }


    // =================================================
    // 2. UPDATE PERSONAL DETAILS
    // =================================================

    @Override
    @Transactional
    public UserDto updateProfile(
            UpdateProfileRequestDto dto) {

        User user = getCurrentUser();


        // Validate trimmed names

        String firstName =
                dto.getFirstName().trim();

        String lastName =
                dto.getLastName().trim();

        if (firstName.length() < 2) {

            throw new BadRequestException(
                    "First name must contain at least 2 characters"
            );
        }

        if (lastName.length() < 2) {

            throw new BadRequestException(
                    "Last name must contain at least 2 characters"
            );
        }


        // Update basic user information

        user.setFirstName(firstName);

        user.setLastName(lastName);

        user.setPhoneNo(
                normalizeOptionalValue(
                        dto.getContactNumber()
                )
        );


        // Retrieve existing profile

        Profile profile = user.getProfile();


        // Create profile if user does not have one

        if (profile == null) {

            profile = new Profile();
        }


        // Update additional information

        profile.setGender(
                normalizeOptionalValue(
                        dto.getGender()
                )
        );

        profile.setDateOfBirth(
                dto.getDateOfBirth()
        );

        profile.setAbout(
                normalizeOptionalValue(
                        dto.getAbout()
                )
        );


        // Save profile

        Profile savedProfile =
                profileRepository.save(profile);


        // Maintain both sides of relationship

        user.setProfile(savedProfile);

        savedProfile.setUser(user);


        // Save owning side

        User updatedUser =
                userRepository.save(user);


        return userMapper.toUserDto(updatedUser);
    }


    // =================================================
    // 3. UPDATE PROFILE PICTURE
    // =================================================

    @Override
    @Transactional
    public UserDto updateDisplayPicture(
            MultipartFile displayPicture) {

        User user = getCurrentUser();


        // Validate image

        validateProfileImage(displayPicture);


        // Upload image to Cloudinary

        String imageUrl =
                uploadToCloudinary.uploadFile(
                        displayPicture
                );


        // Update image URL in database

        user.setImage(imageUrl);

        User updatedUser =
                userRepository.save(user);


        return userMapper.toUserDto(updatedUser);
    }


    // =================================================
    // 4. GET AUTHENTICATED USER
    // =================================================

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof
                        AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Please login to continue"
            );
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found"
                        )
                );
    }


    // =================================================
    // 5. VALIDATE PROFILE IMAGE
    // =================================================

    private void validateProfileImage(
            MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new BadRequestException(
                    "Please select a profile picture"
            );
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {

            throw new BadRequestException(
                    "Profile picture cannot exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_IMAGE_TYPES.contains(contentType)) {

            throw new BadRequestException(
                    "Only JPEG, PNG and GIF images are allowed"
            );
        }


        // Check whether file contains recognizable image data

        try (InputStream inputStream =
                     file.getInputStream();

             var imageStream =
                     ImageIO.createImageInputStream(inputStream)) {

            if (imageStream == null) {

                throw new BadRequestException(
                        "Invalid image file"
                );
            }

            var readers =
                    ImageIO.getImageReaders(imageStream);

            if (!readers.hasNext()) {

                throw new BadRequestException(
                        "Invalid or unsupported image file"
                );
            }

            var reader = readers.next();

            try {

                reader.setInput(imageStream);

                String format = reader.getFormatName();

                if (!format.equalsIgnoreCase("JPEG") &&
                        !format.equalsIgnoreCase("PNG") &&
                        !format.equalsIgnoreCase("GIF")) {

                    throw new BadRequestException(
                            "Unsupported image format"
                    );
                }

                int width = reader.getWidth(0);

                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0 ||
                        width > 4096 || height > 4096) {

                    throw new BadRequestException(
                            "Image dimensions cannot exceed 4096 x 4096 pixels"
                    );
                }

            } finally {

                reader.dispose();
            }

        } catch (IOException exception) {

            throw new BadRequestException(
                    "Unable to read the selected image"
            );
        }
    }


    // =================================================
    // 6. NORMALIZE OPTIONAL VALUES
    // =================================================

    private String normalizeOptionalValue(
            String value) {

        if (value == null || value.isBlank()) {

            return null;
        }

        return value.trim();
    }
}
