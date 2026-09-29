package com.learnify_backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewerDto {

    private Long id;

    private String firstName;

    private String lastName;

    private String image;
}
