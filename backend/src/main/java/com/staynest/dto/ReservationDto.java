package com.staynest.dto;

import com.staynest.enums.ReservationStatus;
import com.staynest.enums.RoomType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationDto {
    private Long id;
    private Long userId;
    private Long roomId;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in date must be today or in the future")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    @Future(message = "Check-out date must be in the future")
    private LocalDate checkOutDate;

    private BigDecimal totalPrice;
    private ReservationStatus status;
    private LocalDateTime createdAt;

    private String hotelName;
    private String hotelCity;
    private RoomType roomType;
}
