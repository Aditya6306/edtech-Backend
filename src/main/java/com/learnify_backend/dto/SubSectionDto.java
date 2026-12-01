package com.learnify_backend.dto;
import org.springframework.web.multipart.MultipartFile;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubSectionDto {

    private Long id;
    private String title;
    private String description;
    private MultipartFile video;
    private int duration;
    private int orderIndex;
    private Long sectionId;
    private String videoUrl; 
}
