package com.staynest.dto;

import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RoomDto {
    private Long id;
    private Long hotelId;

    @NotNull(message = "Room type is required")
    private RoomType type;

    @NotNull(message = "Room price is required")
    @Positive(message = "Room price must be a positive value")
    private BigDecimal price;

    @NotNull(message = "Room capacity is required")
    @Min(value = 1, message = "Room capacity must be at least 1")
    private Integer capacity;

    private RoomStatus status;
    private LocalDateTime createdAt;
}
