package com.staynest.dto;

import com.staynest.enums.ReservationStatus;
import com.staynest.enums.RoomType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationDto {
    private Long id;
    private Long userId;
    private Long roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BigDecimal totalPrice;
    private ReservationStatus status;
    private LocalDateTime createdAt;

    private String hotelName;
    private String hotelCity;
    private RoomType roomType;
}
