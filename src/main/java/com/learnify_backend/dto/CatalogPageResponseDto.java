package com.learnify_backend.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CatalogPageResponseDto {

    private boolean success;

    private CatalogPageDataDto data;
}