package com.staynest.dto;

import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RoomDto {
    private Long id;
    private Long hotelId;
    private RoomType type;
    private BigDecimal price;
    private Integer capacity;
    private RoomStatus status;
    private LocalDateTime createdAt;
}
