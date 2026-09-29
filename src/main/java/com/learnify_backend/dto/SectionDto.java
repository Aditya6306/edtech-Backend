package com.learnify_backend.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SectionDto {

    private Long id;
    private String sectionName;
    private Long courseId;
    private List<SubSectionDto> subSections;
}