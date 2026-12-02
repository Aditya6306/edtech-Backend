package com.learnify_backend.service;

import com.learnify_backend.dto.SubSectionDto;

public interface SubSectionService {

    SubSectionDto addSubSection(SubSectionDto subSectionDto);

    SubSectionDto updateSubSection(
            Long subSectionId,
            SubSectionDto subSectionDto
    );

    String deleteSubSection(Long subSectionId);
}