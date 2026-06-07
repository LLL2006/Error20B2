package com.ex02.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ArtworkResponse {
    private Long id;
    private String title;
    private String description;
    private Boolean published;
    private Long ownerId;
    private String ownerUsername;
}
