package com.staynest.mapper;

import com.staynest.dto.BookingRecord;
import com.staynest.dto.ReservationDetailDto;
import com.staynest.dto.ReservationDto;
import com.staynest.entity.Payment;
import com.staynest.entity.Reservation;
import com.staynest.entity.Room;
import com.staynest.enums.ReservationStatus;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ReservationMapper {

    public ReservationDto toDto(Reservation reservation) {
        if (reservation == null) {
            return null;
        }
        ReservationDto dto = new ReservationDto();
        dto.setId(reservation.getId());
        if (reservation.getUser() != null) {
            dto.setUserId(reservation.getUser().getId());
        }
        if (reservation.getRoom() != null) {
            dto.setRoomId(reservation.getRoom().getId());
            dto.setRoomType(reservation.getRoom().getType());
            if (reservation.getRoom().getHotel() != null) {
                dto.setHotelName(reservation.getRoom().getHotel().getName());
                dto.setHotelCity(reservation.getRoom().getHotel().getCity());
            }
        }
        dto.setCheckInDate(reservation.getCheckInDate());
        dto.setCheckOutDate(reservation.getCheckOutDate());
        dto.setTotalPrice(reservation.getTotalPrice());
        dto.setStatus(reservation.getStatus());
        dto.setCreatedAt(reservation.getCreatedAt());
        return dto;
    }

    public ReservationDetailDto toDetailDto(Reservation reservation, Payment payment) {
        if (reservation == null) {
            return null;
        }
        ReservationDetailDto dto = new ReservationDetailDto();
        Room room = reservation.getRoom();
        long nights = ChronoUnit.DAYS.between(reservation.getCheckInDate(), reservation.getCheckOutDate());

        dto.setId(reservation.getId());
        if (reservation.getUser() != null) {
            dto.setUserId(reservation.getUser().getId());
        }
        if (room != null) {
            dto.setRoomId(room.getId());
            dto.setRoomType(room.getType());
            dto.setRoomCapacity(room.getCapacity());
            dto.setRoomPricePerNight(room.getPrice());
            if (room.getHotel() != null) {
                dto.setHotelId(room.getHotel().getId());
                dto.setHotelName(room.getHotel().getName());
                dto.setHotelCity(room.getHotel().getCity());
                dto.setHotelAddress(room.getHotel().getAddress());
            }
        }
        dto.setCheckInDate(reservation.getCheckInDate());
        dto.setCheckOutDate(reservation.getCheckOutDate());
        dto.setNights(nights);
        dto.setTotalPrice(reservation.getTotalPrice());
        dto.setStatus(reservation.getStatus());
        dto.setCreatedAt(reservation.getCreatedAt());

        if (payment != null) {
            dto.setPaid(true);
            dto.setTransactionId(payment.getTransactionId());
            dto.setPaymentMethod(payment.getMethod());
            dto.setPaymentStatus(payment.getStatus());
            dto.setPaymentAmount(payment.getAmount());
            dto.setPaymentDate(payment.getPaymentDate());
        }

        return dto;
    }

    public Reservation toEntity(ReservationDto dto) {
        if (dto == null) {
            return null;
        }
        Reservation reservation = new Reservation();
        reservation.setId(dto.getId());
        reservation.setCheckInDate(dto.getCheckInDate());
        reservation.setCheckOutDate(dto.getCheckOutDate());
        reservation.setTotalPrice(dto.getTotalPrice());
        reservation.setStatus(dto.getStatus());
        return reservation;
    }

    public void updateEntity(ReservationDto dto, Reservation entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setCheckInDate(dto.getCheckInDate());
        entity.setCheckOutDate(dto.getCheckOutDate());
        entity.setTotalPrice(dto.getTotalPrice());
        entity.setStatus(dto.getStatus());
    }

    public List<ReservationDto> toDtoList(List<Reservation> reservations) {
        if (reservations == null) {
            return null;
        }
        return reservations.stream().map(this::toDto).collect(Collectors.toList());
    }

    public BookingRecord toBookingRecord(Reservation reservation) {
        if (reservation == null) {
            return null;
        }
        String eventType = "CREATED";
        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            eventType = "PAID";
        } else if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            eventType = "CANCELLED";
        }

        return BookingRecord.builder()
                .reservationId(reservation.getId())
                .userId(reservation.getUser() != null ? reservation.getUser().getId() : null)
                .userEmail(reservation.getUser() != null ? reservation.getUser().getEmail() : null)
                .hotelId(reservation.getRoom() != null && reservation.getRoom().getHotel() != null ? reservation.getRoom().getHotel().getId() : null)
                .hotelName(reservation.getRoom() != null && reservation.getRoom().getHotel() != null ? reservation.getRoom().getHotel().getName() : null)
                .city(reservation.getRoom() != null && reservation.getRoom().getHotel() != null ? reservation.getRoom().getHotel().getCity() : null)
                .roomId(reservation.getRoom() != null ? reservation.getRoom().getId() : null)
                .roomType(reservation.getRoom() != null && reservation.getRoom().getType() != null ? reservation.getRoom().getType().name() : null)
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .totalPrice(reservation.getTotalPrice())
                .status(reservation.getStatus() != null ? reservation.getStatus().name() : null)
                .eventType(eventType)
                .recordedAt(reservation.getCreatedAt())
                .build();
    }
}
