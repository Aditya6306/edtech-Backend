
package com.learnify_backend.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import com.learnify_backend.dto.SectionDto;
import com.learnify_backend.dto.CourseResponseDto;
import com.learnify_backend.dto.SubSectionDto;

import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.Section;
import com.learnify_backend.entity.User;

import com.learnify_backend.repository.CourseRepository;
import com.learnify_backend.repository.SectionRepository;
import com.learnify_backend.repository.UserRepository;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.service.SectionService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class SectionServiceImpl implements SectionService {

    private final SectionRepository sectionRepository;

    private final CourseRepository courseRepository;

    private final UserRepository userRepository;

    private final ModelMapper modelMapper;


    // =====================================================
    // 1. CREATE SECTION
    // =====================================================

    @Override
    @Transactional
    public CourseResponseDto createSection(
            SectionDto sectionDto) {

        // Validate course
        Course course = findCourseById(
                sectionDto.getCourseId()
        );

        // Verify course ownership
        validateCourseOwnership(course);

        // Create section
        Section section = new Section();

        section.setSectionName(
                sectionDto.getSectionName().trim()
        );

        section.setCourse(course);

        section.setSubSections(new ArrayList<>());

        // Save section
        sectionRepository.save(section);

        // Return updated course details
        return mapToCourseResponse(course);
    }


    // =====================================================
    // 2. GET ALL SECTIONS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<SectionDto> getAllSections(Long courseId) {

        Course course = findCourseById(courseId);

        List<Section> sections =
                sectionRepository.findByCourse(course);

        return sections.stream()
                .map(this::mapToSectionDto)
                .collect(Collectors.toList());
    }


    // =====================================================
    // 3. UPDATE SECTION
    // =====================================================

    @Override
    @Transactional
    public SectionDto updateSection(
            Long sectionId,
            SectionDto sectionDto) {

        // Validate section
        Section section = findSectionById(sectionId);

        // Verify ownership
        validateCourseOwnership(
                section.getCourse()
        );

        // Update section name
        section.setSectionName(
                sectionDto.getSectionName().trim()
        );

        // Save updated section
        Section updatedSection =
                sectionRepository.save(section);

        return mapToSectionDto(updatedSection);
    }


    // =====================================================
    // 4. DELETE SECTION
    // =====================================================

    @Override
    @Transactional
    public String deleteSection(Long id) {

        // Validate section
        Section section = findSectionById(id);

        // Verify ownership
        validateCourseOwnership(
                section.getCourse()
        );

        // Delete section
        sectionRepository.delete(section);

        return "Section deleted successfully";
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================


    // Get authenticated user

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


    // Find course by ID

    private Course findCourseById(Long courseId) {

        if (courseId == null || courseId <= 0) {

            throw new BadRequestException(
                    "A valid course ID is required"
            );
        }

        return courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                        + courseId
                        )
                );
    }


    // Find section by ID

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


    // Verify course ownership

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


    // Convert Section entity to SectionDto

    private SectionDto mapToSectionDto(Section section) {

        SectionDto dto = new SectionDto();

        dto.setId(section.getId());

        dto.setSectionName(
                section.getSectionName()
        );

        dto.setCourseId(
                section.getCourse().getId()
        );

        List<SubSectionDto> subSectionDtos =
                new ArrayList<>();

        if (section.getSubSections() != null) {

            subSectionDtos = section.getSubSections()
                    .stream()
                    .map(subSection ->
                            modelMapper.map(
                                    subSection,
                                    SubSectionDto.class
                            )
                    )
                    .collect(Collectors.toList());
        }

        dto.setSubSections(subSectionDtos);

        return dto;
    }


    // Convert Course entity to CourseResponseDto

    private CourseResponseDto mapToCourseResponse(
            Course course) {

        CourseResponseDto dto =
                new CourseResponseDto();

        dto.setId(course.getId());

        dto.setCourseName(
                course.getCourseName()
        );

        dto.setCourseDescription(
                course.getCourseDescription()
        );

        dto.setWhatYouWillLearn(
                course.getWhatYouWillLearn()
        );

        dto.setPrice(course.getPrice());

        dto.setStatus(course.getStatus());

        dto.setThumbnail(course.getThumbnail());

        if (course.getCategory() != null) {

            dto.setCategoryId(
                    course.getCategory().getId()
            );

            dto.setCategoryName(
                    course.getCategory().getName()
            );
        }

        List<SectionDto> sections =
                sectionRepository.findByCourse(course)
                        .stream()
                        .map(this::mapToSectionDto)
                        .collect(Collectors.toList());

        dto.setCourseContent(sections);

        return dto;
    }
}
