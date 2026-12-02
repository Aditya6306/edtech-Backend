package com.learnify_backend.service.impl;
import com.learnify_backend.dto.CategoryDto;
import com.learnify_backend.entity.Category;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import lombok.RequiredArgsConstructor;


import com.learnify_backend.repository.CategoryRepository;
import com.learnify_backend.repository.CourseRepository;
import com.learnify_backend.service.CategoryService;
import com.learnify_backend.dto.CourseResponseDto;
import com.learnify_backend.entity.Course;
import com.learnify_backend.dto.CatalogPageDataDto;
import com.learnify_backend.dto.CatalogPageResponseDto;

@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService{
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;

    @Override
    public CategoryDto createCategory(CategoryDto dto){
        Category category = new Category();
        category.setName(dto.getCategoryName());
        category.setDescription(dto.getDescription());
        Category savedCategory = categoryRepository.save(category);
        CategoryDto catDto = modelMapper.map(savedCategory, CategoryDto.class);
        return catDto;
    }

    @Override
    public List<CategoryDto> getAllCategory(){
        List<Category> categories = categoryRepository.findAll();
        
        List<CategoryDto> categoryDtosWithCourses = new ArrayList<>();
        for(Category category : categories){
            List<Course> courses =
        courseRepository.findByCategoryIdAndStatus(
                category.getId(),
                "Published"
        );
            List<CourseResponseDto> courseResponseDtos = new ArrayList<>();
            for(Course course : courses){
                CourseResponseDto courseResponseDto = modelMapper.map(course, CourseResponseDto.class);
                courseResponseDtos.add(courseResponseDto);
            }
            CategoryDto categoryDto = modelMapper.map(category, CategoryDto.class);
            categoryDto.setCourses(courseResponseDtos);
            categoryDtosWithCourses.add(categoryDto);
        }

        
        
        return categoryDtosWithCourses;
    }

    @Override
    public CategoryDto getCategoryWithCourses(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        List<Course> courses =
                courseRepository.findByCategoryIdAndStatus(
                        categoryId,
                        "Published"
                );

        List<CourseResponseDto> courseResponseDtos = new ArrayList<>();

        for (Course course : courses) {
            CourseResponseDto courseResponseDto =
                    modelMapper.map(course, CourseResponseDto.class);

            courseResponseDtos.add(courseResponseDto);
        }

        CategoryDto categoryDto = modelMapper.map(category, CategoryDto.class);
        categoryDto.setCourses(courseResponseDtos);

        return categoryDto;
    }

    @Override
    public CategoryDto getDifferentCategory(Long categoryId) {

        List<Category> categories = categoryRepository.findAll();

        Category differentCategory = categories.stream()
                .filter(category -> !category.getId().equals(categoryId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No different category found"));

        List<Course> courses =
                courseRepository.findByCategoryIdAndStatus(
                        differentCategory.getId(),
                        "Published"
                );

        List<CourseResponseDto> courseResponseDtos = new ArrayList<>();

        for (Course course : courses) {
            CourseResponseDto courseResponseDto =
                    modelMapper.map(course, CourseResponseDto.class);

            courseResponseDtos.add(courseResponseDto);
        }

        CategoryDto categoryDto =
                modelMapper.map(differentCategory, CategoryDto.class);

        categoryDto.setCourses(courseResponseDtos);

        return categoryDto;
    }
    @Override
    public CatalogPageResponseDto getCatalogPageData(Long categoryId) {

        CategoryDto selectedCategory =
                getCategoryWithCourses(categoryId);

        CategoryDto differentCategory =
                getDifferentCategory(categoryId);

        CatalogPageDataDto data =
                new CatalogPageDataDto(
                        selectedCategory,
                        differentCategory,
                        null
                );

        return new CatalogPageResponseDto(
                true,
                data
        );
    }
}
