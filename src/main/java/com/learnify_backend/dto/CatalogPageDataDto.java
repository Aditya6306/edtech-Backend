package com.learnify_backend.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatalogPageDataDto {

    private CategoryDto selectedCategory;

    private CategoryDto differentCategory;

    private List<CourseResponseDto> mostSellingCourses;
}