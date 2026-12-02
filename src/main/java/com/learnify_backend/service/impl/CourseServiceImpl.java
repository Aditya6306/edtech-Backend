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
import org.springframework.transaction.annotation.Transactional;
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
import java.util.Comparator;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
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
    @Transactional
    public CourseResponseDto createCourse(
            CourseRequestDto courseRequestDto) {

        User instructor = getCurrentUser();

        Category category = findCategoryById(
                courseRequestDto.getCategoryId()
        );

        // Validate price
        // Zero is allowed for free courses

        validateCoursePrice(
                courseRequestDto.getPrice()
        );

        MultipartFile file =
                courseRequestDto.getThumbnailImage();

        if (file == null || file.isEmpty()) {

            throw new BadRequestException(
                    "Course thumbnail is required"
            );
        }

        String imageUrl =
                uploadToCloudinary.uploadFile(file);

        Course course = new Course();

        course.setCourseName(
                courseRequestDto.getCourseName().trim()
        );

        course.setCourseDescription(
                courseRequestDto.getCourseDescription().trim()
        );

        course.setWhatYouWillLearn(
                courseRequestDto.getWhatYouWillLearn().trim()
        );

        course.setPrice(
                courseRequestDto.getPrice()
        );

        course.setThumbnail(imageUrl);

        course.setInstructor(instructor);

        course.setCategory(category);

        course.setStatus("Draft");

        course.setCreatedAt(LocalDateTime.now());

        Course savedCourse =
                courseRepository.save(course);

        return mapToCourseResponse(
                savedCourse,
                instructor
        );
    }


    // =====================================================
    // 2. GET ALL PUBLISHED COURSES
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getAllCourses() {

        User currentUser = getCurrentUserOrNull();

        List<Course> courses =
                courseRepository.findByStatus("Published");

        return courses.stream()
                .map(course ->
                        mapToCourseResponse(
                                course,
                                currentUser
                        )
                )
                .collect(Collectors.toList());
    }


    // =====================================================
    // 3. GET COURSE BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDto getCourseById(Long id) {

        Course course = findCourseById(id);

        User currentUser = getCurrentUserOrNull();

        validateCourseVisibility(
                course,
                currentUser
        );

        return mapToCourseResponse(
                course,
                currentUser
        );
    }


    // =====================================================
    // 4. EDIT COURSE
    // =====================================================

    @Override
    @Transactional
    public CourseResponseDto editCourse(
            CourseRequestDto courseRequestDto) {

        Course course = findCourseById(
                courseRequestDto.getId()
        );

        User currentUser = getCurrentUser();

        validateCourseOwnership(
                course,
                currentUser
        );

        Category updatedCategory = null;

        if (courseRequestDto.getCategoryId() != null) {

            updatedCategory = findCategoryById(
                    courseRequestDto.getCategoryId()
            );
        }

        if (courseRequestDto.getStatus() != null) {

            validateCourseStatus(
                    courseRequestDto.getStatus()
            );
        }

        // Validate updated price if provided

        if (courseRequestDto.getPrice() != null) {

            validateCoursePrice(
                    courseRequestDto.getPrice()
            );
        }

        MultipartFile file =
                courseRequestDto.getThumbnailImage();

        if (file != null && file.isEmpty()) {

            throw new BadRequestException(
                    "Thumbnail file cannot be empty"
            );
        }

        // Update course name

        if (courseRequestDto.getCourseName() != null) {

            course.setCourseName(
                    courseRequestDto.getCourseName().trim()
            );
        }

        // Update description

        if (courseRequestDto.getCourseDescription() != null) {

            course.setCourseDescription(
                    courseRequestDto.getCourseDescription().trim()
            );
        }

        // Update course benefits

        if (courseRequestDto.getWhatYouWillLearn() != null) {

            course.setWhatYouWillLearn(
                    courseRequestDto.getWhatYouWillLearn().trim()
            );
        }

        // Update price

        if (courseRequestDto.getPrice() != null) {

            course.setPrice(
                    courseRequestDto.getPrice()
            );
        }

        // Update category

        if (updatedCategory != null) {

            course.setCategory(updatedCategory);
        }

        // Update status

        if (courseRequestDto.getStatus() != null) {

            course.setStatus(
                    courseRequestDto.getStatus()
            );
        }

        // Update thumbnail

        if (file != null) {

            String imageUrl =
                    uploadToCloudinary.uploadFile(file);

            course.setThumbnail(imageUrl);
        }

        // Validate before publishing

        if ("Published".equals(course.getStatus())) {

            validateCourseForPublishing(course);
        }

        Course updatedCourse =
                courseRepository.save(course);

        return mapToCourseResponse(
                updatedCourse,
                currentUser
        );
    }


    // =====================================================
    // 5. DELETE COURSE
    // =====================================================

    @Override
    @Transactional
    public String deleteCourse(Long id) {

        Course course = findCourseById(id);

        User currentUser = getCurrentUser();

        validateCourseOwnership(
                course,
                currentUser
        );

        courseRepository.delete(course);

        return "Course with ID " + id
                + " has been deleted successfully.";
    }


    // =====================================================
    // 6. GET COURSES BY CATEGORY
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getCoursesByCategory(
            Long categoryId) {

        findCategoryById(categoryId);

        User currentUser = getCurrentUserOrNull();

        List<Course> courses =
                courseRepository.findByCategoryIdAndStatus(
                        categoryId,
                        "Published"
                );

        return courses.stream()
                .map(course ->
                        mapToCourseResponse(
                                course,
                                currentUser
                        )
                )
                .collect(Collectors.toList());
    }


    // =====================================================
    // 7. GET INSTRUCTOR COURSES
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getCoursesByInstructor() {

        User instructor = getCurrentUser();

        List<Course> courses =
                courseRepository.findByInstructorId(
                        instructor.getId()
                );

        return courses.stream()
                .map(course ->
                        mapToCourseResponse(
                                course,
                                instructor
                        )
                )
                .collect(Collectors.toList());
    }


    // =====================================================
    // 8. GET COMPLETE COURSE DETAILS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public CourseDetailsResponse getCourseDetails(
            Long courseId) {

        Course course = findCourseById(courseId);

        User currentUser = getCurrentUserOrNull();

        validateCourseVisibility(
                course,
                currentUser
        );

        CourseDetailsDto courseDetails =
                new CourseDetailsDto();


        // Basic course information

        courseDetails.setId(course.getId());

        courseDetails.setCourseName(
                course.getCourseName()
        );

        courseDetails.setCourseDescription(
                course.getCourseDescription()
        );

        courseDetails.setWhatYouWillLearn(
                course.getWhatYouWillLearn()
        );

        courseDetails.setPrice(course.getPrice());

        courseDetails.setThumbnail(course.getThumbnail());

        courseDetails.setStatus(course.getStatus());

        courseDetails.setTag(course.getTag());


        // Category information

        if (course.getCategory() != null) {

            courseDetails.setCategoryName(
                    course.getCategory().getName()
            );
        }


        // Instructor information

        if (course.getInstructor() != null) {

            User instructor = course.getInstructor();

            InstructorDto instructorDto =
                    new InstructorDto();

            instructorDto.setId(
                    instructor.getId()
            );

            instructorDto.setFirstName(
                    instructor.getFirstName()
            );

            instructorDto.setLastName(
                    instructor.getLastName()
            );

            instructorDto.setImage(
                    instructor.getImage()
            );

            if (instructor.getProfile() != null) {

                instructorDto.setAbout(
                        instructor.getProfile().getAbout()
                );
            }

            courseDetails.setInstructor(instructorDto);
        }


        // Course sections and lectures

        List<SectionDto> sectionDtos =
                mapCourseSections(
                        course,
                        currentUser
                );

        courseDetails.setCourseContent(sectionDtos);


        // Calculate total duration

        int totalDurationInSeconds = 0;

        for (SectionDto sectionDto : sectionDtos) {

            if (sectionDto.getSubSections() != null) {

                for (SubSectionDto lecture :
                        sectionDto.getSubSections()) {

                    totalDurationInSeconds +=
                            lecture.getDuration();
                }
            }
        }


        // Ratings and reviews

        List<RatingAndReviewDto> reviewDtos =
                new ArrayList<>();

        int totalRating = 0;

        if (course.getRatingsAndReviews() != null) {

            for (RatingAndReview review :
                    course.getRatingsAndReviews()) {

                RatingAndReviewDto reviewDto =
                        new RatingAndReviewDto();

                reviewDto.setId(review.getId());

                reviewDto.setRating(review.getRating());

                reviewDto.setReview(review.getReview());

                if (review.getUser() != null) {

                    ReviewerDto reviewerDto =
                            new ReviewerDto();

                    reviewerDto.setId(
                            review.getUser().getId()
                    );

                    reviewerDto.setFirstName(
                            review.getUser().getFirstName()
                    );

                    reviewerDto.setLastName(
                            review.getUser().getLastName()
                    );

                    reviewerDto.setImage(
                            review.getUser().getImage()
                    );

                    reviewDto.setUser(reviewerDto);
                }

                reviewDtos.add(reviewDto);

                totalRating += review.getRating();
            }
        }

        courseDetails.setRatingAndReviews(reviewDtos);


        // Calculate average rating

        int reviewCount = reviewDtos.size();

        courseDetails.setReviewCount(reviewCount);

        double averageRating = 0;

        if (reviewCount > 0) {

            averageRating =
                    (double) totalRating / reviewCount;
        }

        courseDetails.setAverageRating(averageRating);


        // Enrolled students count

        int studentsEnrolledCount = 0;

        if (course.getStudentsEnrolled() != null) {

            studentsEnrolledCount =
                    course.getStudentsEnrolled().size();
        }

        courseDetails.setStudentsEnrolledCount(
                studentsEnrolledCount
        );


        // Created date

        courseDetails.setCreatedAt(
                course.getCreatedAt()
        );


        // Return complete course details

        String totalDuration =
                formatDuration(totalDurationInSeconds);

        return new CourseDetailsResponse(
                courseDetails,
                totalDuration
        );
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================


    // -----------------------------------------------------
    // Validate course price
    // -----------------------------------------------------

    private void validateCoursePrice(Double price) {

        if (price == null ||
                !Double.isFinite(price) ||
                price < 0) {

            throw new BadRequestException(
                    "Course price must be zero or greater"
            );
        }
    }


    // -----------------------------------------------------
    // Get authenticated user or null for guest
    // -----------------------------------------------------

    private User getCurrentUserOrNull() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            return null;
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
    // Get authenticated user
    // -----------------------------------------------------

    private User getCurrentUser() {

        User currentUser = getCurrentUserOrNull();

        if (currentUser == null) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Please login to continue"
            );
        }

        return currentUser;
    }


    // -----------------------------------------------------
    // Find course by ID
    // -----------------------------------------------------

    private Course findCourseById(Long id) {

        if (id == null || id <= 0) {

            throw new BadRequestException(
                    "A valid course ID is required"
            );
        }

        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: " + id
                        )
                );
    }


    // -----------------------------------------------------
    // Find category by ID
    // -----------------------------------------------------

    private Category findCategoryById(Long id) {

        if (id == null || id <= 0) {

            throw new BadRequestException(
                    "A valid category ID is required"
            );
        }

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id
                        )
                );
    }


    // -----------------------------------------------------
    // Check course ownership
    // -----------------------------------------------------

    private boolean isCourseOwner(
            Course course,
            User currentUser) {

        return currentUser != null &&
                course.getInstructor() != null &&
                Objects.equals(
                        course.getInstructor().getId(),
                        currentUser.getId()
                );
    }


    // -----------------------------------------------------
    // Validate course ownership
    // -----------------------------------------------------

    private void validateCourseOwnership(
            Course course,
            User currentUser) {

        if (!isCourseOwner(course, currentUser)) {

            throw new AccessDeniedException(
                    "You do not have permission to modify this course"
            );
        }
    }


    // -----------------------------------------------------
    // Check student enrollment
    // -----------------------------------------------------

    private boolean isStudentEnrolled(
            Course course,
            User currentUser) {

        if (currentUser == null ||
                course.getStudentsEnrolled() == null) {

            return false;
        }

        return course.getStudentsEnrolled()
                .stream()
                .anyMatch(student ->
                        Objects.equals(
                                student.getId(),
                                currentUser.getId()
                        )
                );
    }


    // -----------------------------------------------------
    // Check full course access
    // -----------------------------------------------------

    private boolean hasFullCourseAccess(
            Course course,
            User currentUser) {

        if (isCourseOwner(course, currentUser)) {

            return true;
        }

        if (!"Published".equals(course.getStatus())) {

            return false;
        }

        return isStudentEnrolled(
                course,
                currentUser
        );
    }


    // -----------------------------------------------------
    // Check individual lecture access
    // -----------------------------------------------------

    private boolean canAccessLecture(
            Course course,
            SubSection lecture,
            boolean fullCourseAccess) {

        if (fullCourseAccess) {

            return true;
        }

        return "Published".equals(course.getStatus()) &&
                lecture.isFreePreview();
    }


    // -----------------------------------------------------
    // Validate course visibility
    // -----------------------------------------------------

    private void validateCourseVisibility(
            Course course,
            User currentUser) {

        if ("Published".equals(course.getStatus())) {

            return;
        }

        if (!isCourseOwner(course, currentUser)) {

            throw new ResourceNotFoundException(
                    "Course not found"
            );
        }
    }


    // -----------------------------------------------------
    // Convert lecture entity into DTO
    // -----------------------------------------------------

    private SubSectionDto mapLectureToDto(
            Course course,
            Section section,
            SubSection lecture,
            boolean fullCourseAccess) {

        SubSectionDto lectureDto =
                new SubSectionDto();

        lectureDto.setId(
                lecture.getId()
        );

        lectureDto.setTitle(
                lecture.getTitle()
        );

        lectureDto.setDescription(
                lecture.getDescription()
        );

        lectureDto.setDuration(
                lecture.getDuration()
        );

        lectureDto.setOrderIndex(
                lecture.getOrderIndex()
        );

        lectureDto.setSectionId(
                section.getId()
        );

        lectureDto.setFreePreview(
                lecture.isFreePreview()
        );

        boolean accessible =
                canAccessLecture(
                        course,
                        lecture,
                        fullCourseAccess
                );

        lectureDto.setAccessible(accessible);

        // Do not expose stored Cloudinary URLs

        lectureDto.setVideoUrl(null);

        if (accessible) {

            lectureDto.setPlaybackUrl(
                    "/api/course/subsection/"
                            + lecture.getId()
                            + "/playback"
            );

        } else {

            lectureDto.setPlaybackUrl(null);
        }

        return lectureDto;
    }


    // -----------------------------------------------------
    // Convert course sections into DTOs
    // -----------------------------------------------------

    private List<SectionDto> mapCourseSections(
            Course course,
            User currentUser) {

        List<SectionDto> sectionDtos =
                new ArrayList<>();

        boolean fullCourseAccess =
                hasFullCourseAccess(
                        course,
                        currentUser
                );

        if (course.getSections() == null) {

            return sectionDtos;
        }

        for (Section section : course.getSections()) {

            SectionDto sectionDto =
                    new SectionDto();

            sectionDto.setId(
                    section.getId()
            );

            sectionDto.setSectionName(
                    section.getSectionName()
            );

            sectionDto.setCourseId(
                    course.getId()
            );

            List<SubSectionDto> lectureDtos =
                    new ArrayList<>();

            if (section.getSubSections() != null) {

                for (SubSection lecture :
                        section.getSubSections()) {

                    SubSectionDto lectureDto =
                            mapLectureToDto(
                                    course,
                                    section,
                                    lecture,
                                    fullCourseAccess
                            );

                    lectureDtos.add(lectureDto);
                }
            }

            lectureDtos.sort(
                    Comparator.comparingInt(
                            SubSectionDto::getOrderIndex
                    )
            );

            sectionDto.setSubSections(lectureDtos);

            sectionDtos.add(sectionDto);
        }

        return sectionDtos;
    }


    // -----------------------------------------------------
    // Convert course into response DTO
    // -----------------------------------------------------

    private CourseResponseDto mapToCourseResponse(
            Course course,
            User currentUser) {

        CourseResponseDto dto =
                new CourseResponseDto();

        dto.setId(course.getId());

        dto.setCourseName(course.getCourseName());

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

        dto.setCourseContent(
                mapCourseSections(
                        course,
                        currentUser
                )
        );

        return dto;
    }


    // -----------------------------------------------------
    // Validate course status
    // -----------------------------------------------------

    private void validateCourseStatus(String status) {

        if (!"Draft".equals(status) &&
                !"Published".equals(status)) {

            throw new BadRequestException(
                    "Course status must be Draft or Published"
            );
        }
    }


    // -----------------------------------------------------
    // Validate course before publishing
    // -----------------------------------------------------

    private void validateCourseForPublishing(Course course) {

        if (course.getCourseName() == null ||
                course.getCourseName().isBlank()) {

            throw new BadRequestException(
                    "Course title is required before publishing"
            );
        }

        if (course.getCourseDescription() == null ||
                course.getCourseDescription().isBlank()) {

            throw new BadRequestException(
                    "Course description is required before publishing"
            );
        }

        if (course.getWhatYouWillLearn() == null ||
                course.getWhatYouWillLearn().isBlank()) {

            throw new BadRequestException(
                    "Course benefits are required before publishing"
            );
        }

        // Both free and paid courses are supported

        validateCoursePrice(course.getPrice());

        if (course.getCategory() == null) {

            throw new BadRequestException(
                    "Course category is required before publishing"
            );
        }

        if (course.getThumbnail() == null ||
                course.getThumbnail().isBlank()) {

            throw new BadRequestException(
                    "Course thumbnail is required before publishing"
            );
        }

        if (course.getSections() == null ||
                course.getSections().isEmpty()) {

            throw new BadRequestException(
                    "Please add at least one section before publishing"
            );
        }

        for (Section section : course.getSections()) {

            if (section.getSubSections() == null ||
                    section.getSubSections().isEmpty()) {

                throw new BadRequestException(
                        "Please add at least one lecture in section: "
                                + section.getSectionName()
                );
            }

            for (SubSection lecture :
                    section.getSubSections()) {

                boolean protectedVideoAvailable =
                        lecture.getVideoPublicId() != null &&
                        !lecture.getVideoPublicId().isBlank() &&
                        lecture.getVideoFormat() != null &&
                        !lecture.getVideoFormat().isBlank();

                boolean legacyVideoAvailable =
                        lecture.getVideoUrl() != null &&
                        !lecture.getVideoUrl().isBlank();

                if (!protectedVideoAvailable &&
                        !legacyVideoAvailable) {

                    throw new BadRequestException(
                            "Video is missing for lecture: "
                                    + lecture.getTitle()
                    );
                }
            }
        }
    }


    // -----------------------------------------------------
    // Format course duration
    // -----------------------------------------------------

    private String formatDuration(int totalSeconds) {

        int hours = totalSeconds / 3600;

        int minutes = (totalSeconds % 3600) / 60;

        int seconds = totalSeconds % 60;

        if (hours > 0) {

            return String.format(
                    "%dh %dm",
                    hours,
                    minutes
            );
        }

        if (minutes > 0) {

            return String.format(
                    "%dm %ds",
                    minutes,
                    seconds
            );
        }

        return String.format(
                "%ds",
                seconds
        );
    }
}