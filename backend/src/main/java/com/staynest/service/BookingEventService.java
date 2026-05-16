package com.staynest.service;

import com.staynest.entity.Reservation;
import com.staynest.entity.enums.ReservationStatus;
import com.staynest.storage.BookingDataStore;
import com.staynest.storage.BookingRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingEventService {

    private final BookingDataStore bookingDataStore;

    public void record(Reservation reservation, String eventType) {
        BookingRecord record = BookingRecord.builder()
                .reservationId(reservation.getId())
                .userId(reservation.getUser().getId())
                .userEmail(reservation.getUser().getEmail())
                .hotelId(reservation.getRoom().getHotel().getId())
                .hotelName(reservation.getRoom().getHotel().getName())
                .city(reservation.getRoom().getHotel().getCity())
                .roomId(reservation.getRoom().getId())
                .roomType(reservation.getRoom().getType().name())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .totalPrice(reservation.getTotalPrice())
                .status(reservation.getStatus().name())
                .eventType(eventType)
                .recordedAt(LocalDateTime.now())
                .build();
        bookingDataStore.saveEvent(record);
    }

    public void recordStatusChange(Reservation reservation, ReservationStatus newStatus) {
        reservation.setStatus(newStatus);
        record(reservation, "STATUS_" + newStatus.name());
    }
}
