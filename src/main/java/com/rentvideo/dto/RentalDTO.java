package com.rentvideo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalDTO {
    private Long id;
    private Long userId;
    private Long videoId;
    private String videoTitle;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private Boolean isActive;
}
