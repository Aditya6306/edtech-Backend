package com.learnify_backend.service.impl;

import org.springframework.stereotype.Service;
import com.learnify_backend.dto.SubSectionDto;
import com.learnify_backend.service.SubSectionService;

import lombok.RequiredArgsConstructor;

import com.learnify_backend.entity.SubSection;
import com.learnify_backend.entity.Section;
import com.learnify_backend.repository.SectionRepository;
import org.springframework.web.multipart.MultipartFile;
import com.learnify_backend.service.UploadToCloudinary;
import com.learnify_backend.repository.SubSectionRepository;
import com.learnify_backend.entity.SubSection;
import org.modelmapper.ModelMapper;

@Service 
@RequiredArgsConstructor 
public class SubSectionImpl implements SubSectionService {

    private final SectionRepository sectionRepository;
    private final UploadToCloudinary uploadToCloudinary; 
    private final SubSectionRepository subSectionRepository;
    private final ModelMapper modelMapper;

    @Override
    public SubSectionDto addSubSection(SubSectionDto subSectionDto) {

        SubSection subSection = new SubSection();

        Section section = sectionRepository.findById(subSectionDto.getSectionId())
                .orElseThrow(() -> new RuntimeException("Section not found with id: " + subSectionDto.getSectionId()));

        subSection.setSection(section);

        subSection.setTitle(subSectionDto.getTitle());
        subSection.setDescription(subSectionDto.getDescription());

        MultipartFile video = subSectionDto.getVideo();
        String videoUrl = uploadToCloudinary.uploadFile(video); 
        subSection.setVideoUrl(videoUrl);
        SubSection savedSubSection = subSectionRepository.save(subSection);
        return modelMapper.map(savedSubSection, SubSectionDto.class);
    }
    
}
