package com.learnify_backend.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.learnify_backend.dto.CourseRequestDto;
import com.learnify_backend.dto.CourseResponseDto;
import com.learnify_backend.entity.Course;
import com.learnify_backend.entity.User;
import com.learnify_backend.entity.Category;
import com.learnify_backend.repository.CategoryRepository;
import com.learnify_backend.repository.UserRepository;
import com.learnify_backend.service.CourseService;
import com.learnify_backend.service.UploadToCloudinary;
import org.springframework.security.core.Authentication;
import ch.qos.logback.core.model.Model;

import com.learnify_backend.repository.CourseRepository;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import java.util.List;
import java.util.stream.Collectors;
// import java.lang.String;
import java.util.ArrayList;
import com.learnify_backend.dto.CourseDetailsDto;
import com.learnify_backend.dto.CourseDetailsResponse;
import com.learnify_backend.dto.InstructorDto;
import com.learnify_backend.dto.RatingAndReviewDto;
import com.learnify_backend.dto.ReviewerDto;
import com.learnify_backend.dto.SectionDto;
import com.learnify_backend.dto.SubSectionDto;

import com.learnify_backend.entity.RatingAndReview;
import com.learnify_backend.entity.Section;
import com.learnify_backend.entity.SubSection;

import java.util.ArrayList;

@RequiredArgsConstructor
@Service
public class CourseServiceImpl implements CourseService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;
    private final UploadToCloudinary uploadToCloudinary;

    @Override
    public CourseResponseDto createCourse(CourseRequestDto courseRequestDto) {
        MultipartFile file = courseRequestDto.getThumbnailImage();

        String imageUrl = uploadToCloudinary.uploadFile(file);
        
        // Convert CourseRequestDto to Course entity
        Course course = new Course();
        course.setThumbnail(imageUrl);
        course.setCourseName(courseRequestDto.getCourseName());
        course.setCourseDescription(courseRequestDto.getCourseDescription());
        course.setWhatYouWillLearn(courseRequestDto.getWhatYouWillLearn());
        course.setPrice(courseRequestDto.getPrice());
        course.setStatus(courseRequestDto.getStatus());

        Authentication authentication =
    SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        User instructor = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Instructor not found"));
        course.setInstructor(instructor);

        Category category = categoryRepository.findById(courseRequestDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        course.setCategory(category);
        // Handle thumbnail upload and set thumbnail URL in course entity
        
        // ArrayList<String> tags = new ArrayList<>();
        // if (courseRequestDto.getTags() != null && !courseRequestDto.getTags().isEmpty()) {
        //     String[] tagsArray = courseRequestDto.getTags().split(",");
        //     for (String tag : tagsArray) {
        //         tags.add(tag.trim());
        //     }
        // }
        // course.setTag(tags);
        // Save the course entity to the database (this is just a placeholder, you need
        // to implement the actual save logic)
        Course savedCourse = courseRepository.save(course);

        // Convert saved Course entity to CourseResponseDto
        CourseResponseDto responseDto = new CourseResponseDto();
        responseDto.setId(savedCourse.getId());
        responseDto.setCourseName(savedCourse.getCourseName());
        responseDto.setCourseDescription(savedCourse.getCourseDescription());
        responseDto.setPrice(savedCourse.getPrice());
        responseDto.setCategoryName(savedCourse.getCategory().getName());
        responseDto.setStatus(savedCourse.getStatus());
        responseDto.setThumbnail(savedCourse.getThumbnail());
        // responseDto.setCourseContent(savedCourse.getSections().stream()
        //         .map(section -> modelMapper.map(section, com.learnify_backend.dto.SectionDto.class))
        //         .collect(Collectors.toList()));
        return responseDto;
    }

    @Override
    public List<CourseResponseDto> getAllCourses() {
        List<Course> courses = courseRepository.findAll();
        return courses.stream()
                .map(course -> modelMapper.map(course, CourseResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public CourseResponseDto getCourseById(Long id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
        return modelMapper.map(course, CourseResponseDto.class);
    }

    @Override
    public CourseResponseDto editCourse(CourseRequestDto courseRequestDto) {

        System.out.println("Course ID:--------------------- -------------------------------------------------------------------------------------------------" + courseRequestDto.getId());
        Course course = courseRepository.findById(courseRequestDto.getId()).orElseThrow(() -> new RuntimeException("Course not found"));
        // course.setCourseName(courseRequestDto.getCourseName());
        // course.setCourseDescription(courseRequestDto.getCourseDescription());
        // course.setWhatYouWillLearn(courseRequestDto.getWhatYouWillLearn());
        // course.setPrice(courseRequestDto.getPrice());
        course.setStatus(courseRequestDto.getStatus());

        // User instructor = userRepository.findById(courseRequestDto.getInstructorId())
        //         .orElseThrow(() -> new RuntimeException("Instructor not found"));
        // course.setInstructor(instructor);

        // Category category = categoryRepository.findById(courseRequestDto.getCategoryId())
        //         .orElseThrow(() -> new RuntimeException("Category not found"));
        // course.setCategory(category);
        // Handle thumbnail upload and set thumbnail URL in course entity
        // course.setThumbnail(courseRequestDto.getThumbnailImage()); // This is just a placeholder, you need to implement the
                                                              // actual upload logic

        Course updatedCourse = courseRepository.save(course);
        return modelMapper.map(updatedCourse, CourseResponseDto.class);
    }

    @Override
    public String deleteCourse(Long id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
        courseRepository.delete(course);
        return "Course with ID " + id + " has been deleted successfully.";
    }

    @Override
    public List<CourseResponseDto> getCoursesByCategory(Long categoryId) {
        List<Course> courses = courseRepository.findByCategory_Id(categoryId);
        return courses.stream()
                .map(course -> modelMapper.map(course, CourseResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseResponseDto> getCoursesByInstructor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        long id = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Instructor not found"))
                .getId();
        List<Course> courses = courseRepository.findByInstructorId(id);
        return courses.stream()
                .map(course -> modelMapper.map(course, CourseResponseDto.class))
                .collect(Collectors.toList());
    }

    

    @Override
    public CourseDetailsResponse getCourseDetails(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        CourseDetailsDto courseDetails = new CourseDetailsDto();

        // Basic course information
        courseDetails.setId(course.getId());
        courseDetails.setCourseName(course.getCourseName());
        courseDetails.setCourseDescription(course.getCourseDescription());
        courseDetails.setWhatYouWillLearn(course.getWhatYouWillLearn());
        courseDetails.setPrice(course.getPrice());
        courseDetails.setThumbnail(course.getThumbnail());
        courseDetails.setStatus(course.getStatus());
        courseDetails.setTag(course.getTag());

        // Category
        if (course.getCategory() != null) {
            courseDetails.setCategoryName(
                    course.getCategory().getName()
            );
        }

        // Instructor
        if (course.getInstructor() != null) {

            User instructor = course.getInstructor();

            InstructorDto instructorDto = new InstructorDto();

            instructorDto.setId(instructor.getId());
            instructorDto.setFirstName(instructor.getFirstName());
            instructorDto.setLastName(instructor.getLastName());
            instructorDto.setImage(instructor.getImage());

            if (instructor.getProfile() != null) {
                instructorDto.setAbout(
                        instructor.getProfile().getAbout()
                );
            }

            courseDetails.setInstructor(instructorDto);
        }

        // Course content
        List<SectionDto> sectionDtos = new ArrayList<>();

        int totalDurationInSeconds = 0;

        if (course.getSections() != null) {

            for (Section section : course.getSections()) {

                SectionDto sectionDto = new SectionDto();

                sectionDto.setId(section.getId());
                sectionDto.setSectionName(section.getSectionName());
                sectionDto.setCourseId(course.getId());

                List<SubSectionDto> subSectionDtos = new ArrayList<>();

                if (section.getSubSections() != null) {

                    for (SubSection subSection : section.getSubSections()) {

                        SubSectionDto subSectionDto =
                                new SubSectionDto();

                        subSectionDto.setId(subSection.getId());
                        subSectionDto.setTitle(subSection.getTitle());
                        subSectionDto.setDescription(
                                subSection.getDescription()
                        );
                        subSectionDto.setVideoUrl(
                                subSection.getVideoUrl()
                        );
                        subSectionDto.setDuration(
                                subSection.getDuration()
                        );
                        subSectionDto.setOrderIndex(
                                subSection.getOrderIndex()
                        );

                        subSectionDtos.add(subSectionDto);

                        totalDurationInSeconds +=
                                subSection.getDuration();
                    }
                }

                sectionDto.setSubSections(subSectionDtos);

                sectionDtos.add(sectionDto);
            }
        }

        courseDetails.setCourseContent(sectionDtos);

        // Ratings and reviews
        List<RatingAndReviewDto> reviewDtos = new ArrayList<>();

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

                    reviewerDto.setId(review.getUser().getId());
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

        int reviewCount = reviewDtos.size();

        courseDetails.setReviewCount(reviewCount);

        double averageRating = 0;

        if (reviewCount > 0) {
            averageRating =
                    (double) totalRating / reviewCount;
        }

        courseDetails.setAverageRating(averageRating);

        // Students
        int studentsEnrolledCount = 0;

        if (course.getStudentsEnrolled() != null) {
            studentsEnrolledCount =
                    course.getStudentsEnrolled().size();
        }

        courseDetails.setStudentsEnrolledCount(
                studentsEnrolledCount
        );

        // Created date
        courseDetails.setCreatedAt(course.getCreatedAt());

        // Total duration
        String totalDuration =
                formatDuration(totalDurationInSeconds);

        return new CourseDetailsResponse(
                courseDetails,
                totalDuration
        );
    }

    private String formatDuration(int totalSeconds) {

        int hours = totalSeconds / 3600;

        int minutes =
                (totalSeconds % 3600) / 60;

        int seconds =
                totalSeconds % 60;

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
