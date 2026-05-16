package com.staynest.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Serializable booking snapshot written to file storage (JSON).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRecord {
    private Long reservationId;
    private Long userId;
    private String userEmail;
    private Long hotelId;
    private String hotelName;
    private String city;
    private Long roomId;
    private String roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BigDecimal totalPrice;
    private String status;
    private String eventType;
    private LocalDateTime recordedAt;
}
