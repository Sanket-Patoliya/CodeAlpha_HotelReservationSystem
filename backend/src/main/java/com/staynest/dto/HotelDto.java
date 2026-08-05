package com.staynest.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class HotelDto {
    private Long id;

    @NotBlank(message = "Hotel name is required")
    private String name;

    private String description;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Address is required")
    private String address;

    private Double rating;
    private String imageUrl;
    private LocalDateTime createdAt;
}
