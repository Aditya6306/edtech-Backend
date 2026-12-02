
package com.learnify_backend.service.impl;

import com.learnify_backend.dto.CourseRequestDto;
import com.learnify_backend.dto.CourseResponseDto;
import com.learnify_backend.dto.CourseDetailsDto;
import com.learnify_backend.dto.CourseDetailsResponse;
import com.learnify_backend.dto.InstructorDto;
import com.learnify_backend.dto.RatingAndReviewDto;
import com.learnify_backend.dto.ReviewerDto;
import com.learnify_backend.dto.SectionDto;
import com.learnify_backend.dto.SubSectionDto;
import org.springframework.transaction.annotation.Transactional;
import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.User;
import com.learnify_backend.entity.Category;
import com.learnify_backend.entity.RatingAndReview;
import com.learnify_backend.entity.Section;
import com.learnify_backend.entity.SubSection;

import com.learnify_backend.exception.BadRequestException;
import com.learnify_backend.exception.ResourceNotFoundException;

import com.learnify_backend.repository.CategoryRepository;
import com.learnify_backend.repository.UserRepository;
import com.learnify_backend.repository.CourseRepository;

import com.learnify_backend.service.CourseService;
import com.learnify_backend.service.UploadToCloudinary;

import lombok.RequiredArgsConstructor;

import org.modelmapper.ModelMapper;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CourseServiceImpl implements CourseService {

    private final UserRepository userRepository;

    private final CategoryRepository categoryRepository;

    private final CourseRepository courseRepository;

    private final ModelMapper modelMapper;

    private final UploadToCloudinary uploadToCloudinary;

    // =====================================================
    // 1. CREATE COURSE
    // =====================================================

    @Override
    public CourseResponseDto createCourse(
            CourseRequestDto courseRequestDto) {

        // Get authenticated user
        User instructor = getCurrentUser();

        // Validate category
        Category category = findCategoryById(
                courseRequestDto.getCategoryId());

        // Validate thumbnail
        MultipartFile file = courseRequestDto.getThumbnailImage();

        if (file == null || file.isEmpty()) {

            throw new BadRequestException(
                    "Course thumbnail is required");
        }

        // Upload thumbnail after validation
        String imageUrl = uploadToCloudinary.uploadFile(file);

        // Create course entity
        Course course = new Course();

        course.setCourseName(
                courseRequestDto.getCourseName().trim());

        course.setCourseDescription(
                courseRequestDto.getCourseDescription().trim());

        course.setWhatYouWillLearn(
                courseRequestDto.getWhatYouWillLearn().trim());

        course.setPrice(
                courseRequestDto.getPrice());

        course.setThumbnail(imageUrl);

        course.setInstructor(instructor);

        course.setCategory(category);

        // Newly created courses must be drafts
        course.setStatus("Draft");

        course.setCreatedAt(LocalDateTime.now());

        // Save course
        Course savedCourse = courseRepository.save(course);

        return mapToCourseResponse(savedCourse);
    }

    // =====================================================
    // 2. GET ALL COURSES
    // =====================================================

    @Override
    public List<CourseResponseDto> getAllCourses() {

        List<Course> courses = courseRepository.findByStatus("Published");

        return courses.stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // 3. GET COURSE BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDto getCourseById(Long id) {

        Course course = findCourseById(id);

        validateCourseVisibility(course);

        return mapToCourseResponse(course);
    }

    // =====================================================
    // 4. EDIT COURSE
    // =====================================================

    @Override
    @Transactional
    public CourseResponseDto editCourse(
            CourseRequestDto courseRequestDto) {

        // Validate course ID and fetch course
        Course course = findCourseById(
                courseRequestDto.getId());

        // Only the course owner can edit it
        validateCourseOwnership(course);

        // Validate category if provided
        Category updatedCategory = null;

        if (courseRequestDto.getCategoryId() != null) {

            updatedCategory = findCategoryById(
                    courseRequestDto.getCategoryId());
        }

        // Validate status if provided
        if (courseRequestDto.getStatus() != null) {

            validateCourseStatus(
                    courseRequestDto.getStatus());
        }

        // Validate thumbnail if provided
        MultipartFile file = courseRequestDto.getThumbnailImage();

        if (file != null && file.isEmpty()) {

            throw new BadRequestException(
                    "Thumbnail file cannot be empty");
        }

        // Update course name
        if (courseRequestDto.getCourseName() != null) {

            course.setCourseName(
                    courseRequestDto.getCourseName().trim());
        }

        // Update course description
        if (courseRequestDto.getCourseDescription() != null) {

            course.setCourseDescription(
                    courseRequestDto.getCourseDescription().trim());
        }

        // Update course benefits
        if (courseRequestDto.getWhatYouWillLearn() != null) {

            course.setWhatYouWillLearn(
                    courseRequestDto.getWhatYouWillLearn().trim());
        }

        // Update course price
        if (courseRequestDto.getPrice() != null) {

            course.setPrice(
                    courseRequestDto.getPrice());
        }

        // Update course category
        if (updatedCategory != null) {

            course.setCategory(updatedCategory);
        }

        // Update course status
        if (courseRequestDto.getStatus() != null) {

            course.setStatus(
                    courseRequestDto.getStatus());
        }

        // Update thumbnail
        if (file != null) {

            String imageUrl = uploadToCloudinary.uploadFile(file);

            course.setThumbnail(imageUrl);
        }

        if ("Published".equals(course.getStatus())) {
            validateCourseForPublishing(course);
        }

        // Save updated course
        Course updatedCourse = courseRepository.save(course);

        return mapToCourseResponse(updatedCourse);
    }

    // =====================================================
    // 5. DELETE COURSE
    // =====================================================

    @Override
    public String deleteCourse(Long id) {

        Course course = findCourseById(id);

        // Verify ownership before deleting
        validateCourseOwnership(course);

        courseRepository.delete(course);

        return "Course with ID " + id
                + " has been deleted successfully.";
    }

    // =====================================================
    // 6. GET COURSES BY CATEGORY
    // =====================================================

    @Override
    public List<CourseResponseDto> getCoursesByCategory(
            Long categoryId) {

        // Verify category exists
        findCategoryById(categoryId);

        List<Course> courses = courseRepository.findByCategoryIdAndStatus(
                categoryId,
                "Published");

        return courses.stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // 7. GET INSTRUCTOR COURSES
    // =====================================================

    @Override
    public List<CourseResponseDto> getCoursesByInstructor() {

        User instructor = getCurrentUser();

        List<Course> courses = courseRepository.findByInstructorId(
                instructor.getId());

        return courses.stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    // =====================================================
    // 8. GET COMPLETE COURSE DETAILS
    // =====================================================

    @Override
    public CourseDetailsResponse getCourseDetails(
            Long courseId) {

        Course course = findCourseById(courseId);
        validateCourseVisibility(course);

        CourseDetailsDto courseDetails = new CourseDetailsDto();

        // -------------------------------------------------
        // Basic course information
        // -------------------------------------------------

        courseDetails.setId(course.getId());

        courseDetails.setCourseName(
                course.getCourseName());

        courseDetails.setCourseDescription(
                course.getCourseDescription());

        courseDetails.setWhatYouWillLearn(
                course.getWhatYouWillLearn());

        courseDetails.setPrice(course.getPrice());

        courseDetails.setThumbnail(course.getThumbnail());

        courseDetails.setStatus(course.getStatus());

        courseDetails.setTag(course.getTag());

        // -------------------------------------------------
        // Category information
        // -------------------------------------------------

        if (course.getCategory() != null) {

            courseDetails.setCategoryName(
                    course.getCategory().getName());
        }

        // -------------------------------------------------
        // Instructor information
        // -------------------------------------------------

        if (course.getInstructor() != null) {

            User instructor = course.getInstructor();

            InstructorDto instructorDto = new InstructorDto();

            instructorDto.setId(
                    instructor.getId());

            instructorDto.setFirstName(
                    instructor.getFirstName());

            instructorDto.setLastName(
                    instructor.getLastName());

            instructorDto.setImage(
                    instructor.getImage());

            if (instructor.getProfile() != null) {

                instructorDto.setAbout(
                        instructor.getProfile().getAbout());
            }

            courseDetails.setInstructor(instructorDto);
        }

        // -------------------------------------------------
        // Course sections and subsections
        // -------------------------------------------------

        List<SectionDto> sectionDtos = new ArrayList<>();

        int totalDurationInSeconds = 0;

        if (course.getSections() != null) {

            for (Section section : course.getSections()) {

                SectionDto sectionDto = new SectionDto();

                sectionDto.setId(section.getId());

                sectionDto.setSectionName(
                        section.getSectionName());

                sectionDto.setCourseId(course.getId());

                List<SubSectionDto> subSectionDtos = new ArrayList<>();

                if (section.getSubSections() != null) {

                    for (SubSection subSection : section.getSubSections()) {

                        SubSectionDto subSectionDto = new SubSectionDto();

                        subSectionDto.setId(
                                subSection.getId());

                        subSectionDto.setTitle(
                                subSection.getTitle());

                        subSectionDto.setDescription(
                                subSection.getDescription());

                        subSectionDto.setVideoUrl(
                                subSection.getVideoUrl());

                        subSectionDto.setDuration(
                                subSection.getDuration());

                        subSectionDto.setOrderIndex(
                                subSection.getOrderIndex());

                        subSectionDtos.add(subSectionDto);

                        totalDurationInSeconds += subSection.getDuration();
                    }
                }

                sectionDto.setSubSections(subSectionDtos);

                sectionDtos.add(sectionDto);
            }
        }

        courseDetails.setCourseContent(sectionDtos);

        // -------------------------------------------------
        // Ratings and reviews
        // -------------------------------------------------

        List<RatingAndReviewDto> reviewDtos = new ArrayList<>();

        int totalRating = 0;

        if (course.getRatingsAndReviews() != null) {

            for (RatingAndReview review : course.getRatingsAndReviews()) {

                RatingAndReviewDto reviewDto = new RatingAndReviewDto();

                reviewDto.setId(review.getId());

                reviewDto.setRating(review.getRating());

                reviewDto.setReview(review.getReview());

                if (review.getUser() != null) {

                    ReviewerDto reviewerDto = new ReviewerDto();

                    reviewerDto.setId(
                            review.getUser().getId());

                    reviewerDto.setFirstName(
                            review.getUser().getFirstName());

                    reviewerDto.setLastName(
                            review.getUser().getLastName());

                    reviewerDto.setImage(
                            review.getUser().getImage());

                    reviewDto.setUser(reviewerDto);
                }

                reviewDtos.add(reviewDto);

                totalRating += review.getRating();
            }
        }

        courseDetails.setRatingAndReviews(reviewDtos);

        // -------------------------------------------------
        // Calculate average rating
        // -------------------------------------------------

        int reviewCount = reviewDtos.size();

        courseDetails.setReviewCount(reviewCount);

        double averageRating = 0;

        if (reviewCount > 0) {

            averageRating = (double) totalRating / reviewCount;
        }

        courseDetails.setAverageRating(averageRating);

        // -------------------------------------------------
        // Enrolled students count
        // -------------------------------------------------

        int studentsEnrolledCount = 0;

        if (course.getStudentsEnrolled() != null) {

            studentsEnrolledCount = course.getStudentsEnrolled().size();
        }

        courseDetails.setStudentsEnrolledCount(
                studentsEnrolledCount);

        // -------------------------------------------------
        // Created date
        // -------------------------------------------------

        courseDetails.setCreatedAt(
                course.getCreatedAt());

        // -------------------------------------------------
        // Calculate total course duration
        // -------------------------------------------------

        String totalDuration = formatDuration(totalDurationInSeconds);

        return new CourseDetailsResponse(
                courseDetails,
                totalDuration);
    }

    // =====================================================
    // HELPER METHODS
    // =====================================================

    // Get authenticated user

    private User getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Please login to continue");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"));
    }

    // Find course and validate course ID

    private Course findCourseById(Long id) {

        if (id == null || id <= 0) {

            throw new BadRequestException(
                    "A valid course ID is required");
        }

        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found with ID: " + id));
    }

    // Find category and validate category ID

    private Category findCategoryById(Long id) {

        if (id == null || id <= 0) {

            throw new BadRequestException(
                    "A valid category ID is required");
        }

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + id));
    }

    // Verify whether current user owns the course

    private void validateCourseOwnership(Course course) {

        User currentUser = getCurrentUser();

        if (course.getInstructor() == null ||
                !Objects.equals(
                        course.getInstructor().getId(),
                        currentUser.getId())) {

            throw new AccessDeniedException(
                    "You do not have permission to modify this course");
        }
    }

    // Validate course publication status

    private void validateCourseStatus(String status) {

        if (!"Draft".equals(status) &&
                !"Published".equals(status)) {

            throw new BadRequestException(
                    "Course status must be Draft or Published");
        }
    }

    private void validateCourseForPublishing(Course course) {

        if (course.getCourseName() == null ||
                course.getCourseName().isBlank()) {

            throw new BadRequestException(
                    "Course title is required before publishing");
        }

        if (course.getCourseDescription() == null ||
                course.getCourseDescription().isBlank()) {

            throw new BadRequestException(
                    "Course description is required before publishing");
        }

        if (course.getWhatYouWillLearn() == null ||
                course.getWhatYouWillLearn().isBlank()) {

            throw new BadRequestException(
                    "Course benefits are required before publishing");
        }

        if (course.getPrice() == null ||
                !Double.isFinite(course.getPrice()) ||
                course.getPrice() <= 0) {

            throw new BadRequestException(
                    "A valid course price is required before publishing");
        }

        if (course.getCategory() == null) {

            throw new BadRequestException(
                    "Course category is required before publishing");
        }

        if (course.getThumbnail() == null ||
                course.getThumbnail().isBlank()) {

            throw new BadRequestException(
                    "Course thumbnail is required before publishing");
        }

        if (course.getSections() == null ||
                course.getSections().isEmpty()) {

            throw new BadRequestException(
                    "Please add at least one section before publishing");
        }

        for (Section section : course.getSections()) {

            if (section.getSubSections() == null ||
                    section.getSubSections().isEmpty()) {

                throw new BadRequestException(
                        "Please add at least one lecture in section: "
                                + section.getSectionName());
            }

            for (SubSection lecture : section.getSubSections()) {

                if (lecture.getVideoUrl() == null ||
                        lecture.getVideoUrl().isBlank()) {

                    throw new BadRequestException(
                            "Video is missing for lecture: "
                                    + lecture.getTitle());
                }
            }
        }
    }

    // Convert Course entity into CourseResponseDto

    private CourseResponseDto mapToCourseResponse(
            Course course) {

        CourseResponseDto dto = new CourseResponseDto();

        dto.setId(course.getId());

        dto.setCourseName(course.getCourseName());

        dto.setCourseDescription(
                course.getCourseDescription());

        dto.setWhatYouWillLearn(
                course.getWhatYouWillLearn());

        dto.setPrice(course.getPrice());

        dto.setStatus(course.getStatus());

        dto.setThumbnail(course.getThumbnail());

        if (course.getCategory() != null) {

            dto.setCategoryId(
                    course.getCategory().getId());

            dto.setCategoryName(
                    course.getCategory().getName());
        }

        List<SectionDto> sectionDtos = new ArrayList<>();

        if (course.getSections() != null) {

            for (Section section : course.getSections()) {

                SectionDto sectionDto = new SectionDto();

                sectionDto.setId(section.getId());

                sectionDto.setSectionName(
                        section.getSectionName());

                sectionDto.setCourseId(course.getId());

                List<SubSectionDto> lectureDtos = new ArrayList<>();

                if (section.getSubSections() != null) {

                    for (SubSection lecture : section.getSubSections()) {

                        SubSectionDto lectureDto = new SubSectionDto();

                        lectureDto.setId(lecture.getId());

                        lectureDto.setTitle(
                                lecture.getTitle());

                        lectureDto.setDescription(
                                lecture.getDescription());

                        lectureDto.setVideoUrl(
                                lecture.getVideoUrl());

                        lectureDto.setDuration(
                                lecture.getDuration());

                        lectureDto.setOrderIndex(
                                lecture.getOrderIndex());

                        lectureDto.setSectionId(
                                section.getId());

                        lectureDtos.add(lectureDto);
                    }
                }

                lectureDtos.sort(
                        java.util.Comparator.comparingInt(
                                SubSectionDto::getOrderIndex));

                sectionDto.setSubSections(lectureDtos);

                sectionDtos.add(sectionDto);
            }
        }

        dto.setCourseContent(sectionDtos);

        return dto;
    }

    // Convert duration in seconds into readable format

    private String formatDuration(int totalSeconds) {

        int hours = totalSeconds / 3600;

        int minutes = (totalSeconds % 3600) / 60;

        int seconds = totalSeconds % 60;

        if (hours > 0) {

            return String.format(
                    "%dh %dm",
                    hours,
                    minutes);
        }

        if (minutes > 0) {

            return String.format(
                    "%dm %ds",
                    minutes,
                    seconds);
        }

        return String.format(
                "%ds",
                seconds);
    }

    private void validateCourseVisibility(Course course) {

        if ("Published".equals(course.getStatus())) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new ResourceNotFoundException(
                    "Course not found");
        }

        User currentUser = getCurrentUser();

        if (course.getInstructor() == null ||
                !Objects.equals(
                        course.getInstructor().getId(),
                        currentUser.getId())) {

            throw new ResourceNotFoundException(
                    "Course not found");
        }
    }
}
