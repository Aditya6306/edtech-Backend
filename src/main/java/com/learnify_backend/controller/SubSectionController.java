package com.learnify_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.learnify_backend.dto.SubSectionDto;
import com.learnify_backend.dto.LecturePlaybackResponse;

import com.learnify_backend.service.SubSectionService;
import com.learnify_backend.service.LecturePlaybackService;

import com.learnify_backend.validation.OnCreate;

import jakarta.validation.groups.Default;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/course/subsection")
@RequiredArgsConstructor
public class SubSectionController {

    private final SubSectionService subSectionService;

    private final LecturePlaybackService lecturePlaybackService;


    // =====================================================
    // 1. CREATE LECTURE
    // =====================================================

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


    // =====================================================
    // 2. UPDATE LECTURE
    // =====================================================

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


    // =====================================================
    // 3. DELETE LECTURE
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSubSection(

            @PathVariable Long id) {

        String response =
                subSectionService.deleteSubSection(id);

        return ResponseEntity.ok(response);
    }


    // =====================================================
    // 4. GET LECTURE PLAYBACK URL
    // =====================================================

    @GetMapping("/{id}/playback")
    public ResponseEntity<LecturePlaybackResponse>
            getLecturePlayback(

                    @PathVariable Long id) {

        String videoUrl =
                lecturePlaybackService.getPlaybackUrl(id);

        LecturePlaybackResponse response =
                new LecturePlaybackResponse(
                        id,
                        videoUrl
                );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}