package com.staynest.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HotelDto {
    private Long id;
    private String name;
    private String description;
    private String city;
    private String address;
    private Double rating;
    private String imageUrl;
    private LocalDateTime createdAt;
}
