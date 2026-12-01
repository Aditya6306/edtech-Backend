package com.learnify_backend.controller;


import org.springframework.web.bind.annotation.PostMapping;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import com.learnify_backend.dto.SubSectionDto;
import org.springframework.http.ResponseEntity;
import com.learnify_backend.service.SubSectionService;





@RestController
@RequestMapping ("/api/course/subsection")
@RequiredArgsConstructor
public class SubSectionController {
    private final SubSectionService subSectionService;

    @PostMapping("/addSubSection")
    public ResponseEntity<SubSectionDto> addSubSection(@ModelAttribute SubSectionDto subSectionDto) {
        SubSectionDto savedSubSection = subSectionService.addSubSection(subSectionDto);
        return ResponseEntity.ok(savedSubSection);
    }
}
