package com.staynest.dto;

import com.staynest.entity.enums.PaymentMethod;
import com.staynest.entity.enums.PaymentStatus;
import com.staynest.entity.enums.ReservationStatus;
import com.staynest.entity.enums.RoomType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationDetailDto {
    private Long id;
    private Long userId;
    private Long roomId;
    private Long hotelId;
    private String hotelName;
    private String hotelCity;
    private String hotelAddress;
    private RoomType roomType;
    private Integer roomCapacity;
    private BigDecimal roomPricePerNight;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private long nights;
    private BigDecimal totalPrice;
    private ReservationStatus status;
    private LocalDateTime createdAt;

    private boolean paid;
    private String transactionId;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal paymentAmount;
    private LocalDateTime paymentDate;
}
