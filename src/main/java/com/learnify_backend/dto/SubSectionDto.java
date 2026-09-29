package com.learnify_backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubSectionDto {

    private Long id;
    private String title;
    private String description;
    private String videoUrl;
    private int duration;
    private int orderIndex;
}
