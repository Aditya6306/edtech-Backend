package com.learnify_backend.service.impl;

import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import com.learnify_backend.dto.SubSectionDto;

import com.learnify_backend.entity.SubSection;
import com.learnify_backend.entity.Section;
import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.User;

import com.learnify_backend.repository.SectionRepository;
import com.learnify_backend.repository.SubSectionRepository;
import com.learnify_backend.repository.UserRepository;

import com.learnify_backend.service.SubSectionService;
import com.learnify_backend.service.UploadToCloudinary;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class SubSectionImpl implements SubSectionService {

    private final SectionRepository sectionRepository;

    private final SubSectionRepository subSectionRepository;

    private final UserRepository userRepository;

    private final UploadToCloudinary uploadToCloudinary;


    // =====================================================
    // 1. CREATE SUBSECTION
    // =====================================================

    @Override
    @Transactional
    public SubSectionDto addSubSection(
            SubSectionDto subSectionDto) {

        // Find parent section

        Section section = findSectionById(
                subSectionDto.getSectionId()
        );

        // Verify course ownership

        validateCourseOwnership(
                section.getCourse()
        );

        // Validate video

        MultipartFile video =
                subSectionDto.getVideo();

        validateVideo(video);

        // Create subsection

        SubSection subSection = new SubSection();

        subSection.setSection(section);

        subSection.setTitle(
                subSectionDto.getTitle().trim()
        );

        subSection.setDescription(
                subSectionDto.getDescription().trim()
        );

        subSection.setDuration(
                subSectionDto.getDuration()
        );

        // Set free preview status

        subSection.setFreePreview(
                Boolean.TRUE.equals(
                        subSectionDto.getFreePreview()
                )
        );

        // Upload authenticated video

        uploadAndSetVideo(
                subSection,
                video
        );

        // Calculate next lecture order

        int nextOrderIndex = 0;

        if (section.getSubSections() != null) {

            nextOrderIndex = section.getSubSections()
                    .stream()
                    .mapToInt(SubSection::getOrderIndex)
                    .max()
                    .orElse(-1) + 1;
        }

        subSection.setOrderIndex(nextOrderIndex);

        // Save subsection

        SubSection savedSubSection =
                subSectionRepository.save(subSection);

        return mapToSubSectionDto(savedSubSection);
    }


    // =====================================================
    // 2. UPDATE SUBSECTION
    // =====================================================

    @Override
    @Transactional
    public SubSectionDto updateSubSection(
            Long subSectionId,
            SubSectionDto subSectionDto) {

        // Find existing subsection

        SubSection subSection =
                findSubSectionById(subSectionId);

        // Verify course ownership

        validateCourseOwnership(
                subSection.getSection().getCourse()
        );

        // Update title if provided

        if (subSectionDto.getTitle() != null) {

            subSection.setTitle(
                    subSectionDto.getTitle().trim()
            );
        }

        // Update description if provided

        if (subSectionDto.getDescription() != null) {

            subSection.setDescription(
                    subSectionDto.getDescription().trim()
            );
        }

        // Update free preview status if provided

        if (subSectionDto.getFreePreview() != null) {

            subSection.setFreePreview(
                    subSectionDto.getFreePreview()
            );
        }

        // Update video only if provided

        MultipartFile video =
                subSectionDto.getVideo();

        if (video != null) {

            validateVideo(video);

            uploadAndSetVideo(
                    subSection,
                    video
            );

            subSection.setDuration(
                    subSectionDto.getDuration()
            );
        }

        // Save updated subsection

        SubSection updatedSubSection =
                subSectionRepository.save(subSection);

        return mapToSubSectionDto(updatedSubSection);
    }


    // =====================================================
    // 3. DELETE SUBSECTION
    // =====================================================

    @Override
    @Transactional
    public String deleteSubSection(Long subSectionId) {

        SubSection subSection =
                findSubSectionById(subSectionId);

        // Verify course ownership

        validateCourseOwnership(
                subSection.getSection().getCourse()
        );

        subSectionRepository.delete(subSection);

        return "Lecture deleted successfully";
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================


    // -----------------------------------------------------
    // Upload authenticated video and store asset details
    // -----------------------------------------------------

    private void uploadAndSetVideo(
            SubSection subSection,
            MultipartFile video) {

        Map<?, ?> uploadResult =
                uploadToCloudinary.uploadProtectedVideo(
                        video
                );

        Object publicId =
                uploadResult.get("public_id");

        Object format =
                uploadResult.get("format");

        Object secureUrl =
                uploadResult.get("secure_url");

        // Verify Cloudinary response

        if (publicId == null ||
                format == null ||
                secureUrl == null) {

            throw new IllegalStateException(
                    "Cloudinary did not return complete video details"
            );
        }

        // Store permanent asset identifiers

        subSection.setVideoPublicId(
                publicId.toString()
        );

        subSection.setVideoFormat(
                format.toString()
        );

        // Store authenticated asset URL for compatibility

        subSection.setVideoUrl(
                secureUrl.toString()
        );
    }


    // -----------------------------------------------------
    // Generate temporary video access URL
    // -----------------------------------------------------

    private String generateLectureVideoUrl(
            SubSection subSection) {

        String publicId =
                subSection.getVideoPublicId();

        String format =
                subSection.getVideoFormat();

        // Newly uploaded authenticated videos

        if (publicId != null &&
                !publicId.isBlank() &&
                format != null &&
                !format.isBlank()) {

            return uploadToCloudinary
                    .generateVideoAccessUrl(
                            publicId,
                            format
                    );
        }

        // Existing legacy videos
        // Temporary compatibility until migration

        return subSection.getVideoUrl();
    }


    // -----------------------------------------------------
    // Find section by ID
    // -----------------------------------------------------

    private Section findSectionById(Long sectionId) {

        if (sectionId == null || sectionId <= 0) {

            throw new BadRequestException(
                    "A valid section ID is required"
            );
        }

        return sectionRepository.findById(sectionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Section not found with ID: "
                                        + sectionId
                        )
                );
    }


    // -----------------------------------------------------
    // Find subsection by ID
    // -----------------------------------------------------

    private SubSection findSubSectionById(
            Long subSectionId) {

        if (subSectionId == null ||
                subSectionId <= 0) {

            throw new BadRequestException(
                    "A valid lecture ID is required"
            );
        }

        return subSectionRepository
                .findById(subSectionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Lecture not found with ID: "
                                        + subSectionId
                        )
                );
    }


    // -----------------------------------------------------
    // Get currently authenticated user
    // -----------------------------------------------------

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Please login to continue"
            );
        }

        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );
    }


    // -----------------------------------------------------
    // Verify course ownership
    // -----------------------------------------------------

    private void validateCourseOwnership(Course course) {

        User currentUser = getCurrentUser();

        if (course.getInstructor() == null ||
                !Objects.equals(
                        course.getInstructor().getId(),
                        currentUser.getId()
                )) {

            throw new AccessDeniedException(
                    "You do not have permission to modify this course"
            );
        }
    }


    // -----------------------------------------------------
    // Validate video file
    // -----------------------------------------------------

    private void validateVideo(MultipartFile video) {

        if (video == null || video.isEmpty()) {

            throw new BadRequestException(
                    "Lecture video is required"
            );
        }

        String contentType =
                video.getContentType();

        if (contentType == null ||
                !contentType.startsWith("video/")) {

            throw new BadRequestException(
                    "Please upload a valid video file"
            );
        }

        // Use a conservative limit for the free plan

        long maxSize = 100L * 1024 * 1024;

        if (video.getSize() > maxSize) {

            throw new BadRequestException(
                    "Video size cannot exceed 100 MB"
            );
        }
    }


    // -----------------------------------------------------
    // Convert entity into instructor response DTO
    // Called after ownership validation
    // -----------------------------------------------------

    private SubSectionDto mapToSubSectionDto(
            SubSection subSection) {

        SubSectionDto dto = new SubSectionDto();

        dto.setId(
                subSection.getId()
        );

        dto.setTitle(
                subSection.getTitle()
        );

        dto.setDescription(
                subSection.getDescription()
        );

        dto.setVideoUrl(
                generateLectureVideoUrl(subSection)
        );

        dto.setDuration(
                subSection.getDuration()
        );

        dto.setOrderIndex(
                subSection.getOrderIndex()
        );

        dto.setSectionId(
                subSection.getSection().getId()
        );

        dto.setFreePreview(
                subSection.isFreePreview()
        );

        return dto;
    }
}