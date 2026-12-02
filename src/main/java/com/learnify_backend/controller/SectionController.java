
package com.learnify_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.learnify_backend.dto.SectionDto;
import com.learnify_backend.dto.CourseResponseDto;

import com.learnify_backend.service.SectionService;
import com.learnify_backend.validation.OnCreate;

import jakarta.validation.groups.Default;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course/section")
public class SectionController {

    private final SectionService sectionService;


    // Create section

    @PostMapping("/addSection")
    public ResponseEntity<CourseResponseDto> createSection(
            @Validated({Default.class, OnCreate.class})
            @RequestBody SectionDto sectionDto) {

        CourseResponseDto createdSection =
                sectionService.createSection(sectionDto);

        return new ResponseEntity<>(
                createdSection,
                HttpStatus.CREATED
        );
    }


    // Get all sections of a course

    @GetMapping("/{id}")
    public ResponseEntity<List<SectionDto>> getAllSections(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                sectionService.getAllSections(id)
        );
    }


    // Update section

    @PutMapping("/{id}")
    public ResponseEntity<SectionDto> updateSection(
            @PathVariable Long id,
            @Valid @RequestBody SectionDto dto) {

        SectionDto updatedSection =
                sectionService.updateSection(id, dto);

        return ResponseEntity.ok(updatedSection);
    }


    // Delete section

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSection(
            @PathVariable Long id) {

        String response =
                sectionService.deleteSection(id);

        return ResponseEntity.ok(response);
    }
}
