package com.rentvideo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoDTO {
    private Long id;
    private String title;
    private String director;
    private String genre;
    private Boolean availableForRent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
