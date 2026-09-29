package com.learnify_backend.service;
import java.util.List;

import com.learnify_backend.dto.CategoryDto;
import com.learnify_backend.dto.CatalogPageResponseDto;

public interface CategoryService {
    public CategoryDto createCategory(CategoryDto dto);
    public List<CategoryDto> getAllCategory();
    public CategoryDto getCategoryWithCourses(Long id);
    CategoryDto getDifferentCategory(Long categoryId);
    CatalogPageResponseDto getCatalogPageData(Long categoryId);
}
