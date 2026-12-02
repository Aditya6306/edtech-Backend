
package com.learnify_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.learnify_backend.dto.SubSectionDto;
import com.learnify_backend.service.SubSectionService;
import com.learnify_backend.validation.OnCreate;

import jakarta.validation.groups.Default;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/course/subsection")
@RequiredArgsConstructor
public class SubSectionController {

    private final SubSectionService subSectionService;


    // Create lecture

    @PostMapping("/addSubSection")
    public ResponseEntity<SubSectionDto> addSubSection(

            @Validated({Default.class, OnCreate.class})
            @ModelAttribute SubSectionDto subSectionDto) {

        SubSectionDto savedSubSection =
                subSectionService.addSubSection(
                        subSectionDto
                );

        return new ResponseEntity<>(
                savedSubSection,
                HttpStatus.CREATED
        );
    }


    // Update lecture

    @PutMapping("/{id}")
    public ResponseEntity<SubSectionDto> updateSubSection(

            @PathVariable Long id,

            @Validated(Default.class)
            @ModelAttribute SubSectionDto subSectionDto) {

        SubSectionDto updatedSubSection =
                subSectionService.updateSubSection(
                        id,
                        subSectionDto
                );

        return ResponseEntity.ok(updatedSubSection);
    }


    // Delete lecture

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSubSection(
            @PathVariable Long id) {

        String response =
                subSectionService.deleteSubSection(id);

        return ResponseEntity.ok(response);
    }
}
