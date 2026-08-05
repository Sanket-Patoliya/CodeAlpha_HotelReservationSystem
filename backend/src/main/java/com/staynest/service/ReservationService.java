package com.staynest.service;

import com.staynest.dto.BookingRecord;
import com.staynest.dto.ReservationDetailDto;
import com.staynest.dto.ReservationDto;
import com.staynest.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {
    List<ReservationDto> getAllReservations();
    List<ReservationDto> getReservationsByUserId(Long userId, Long currentUserId, boolean isAdmin);
    ReservationDto getReservationById(Long id, Long currentUserId, boolean isAdmin);
    ReservationDetailDto getReservationDetail(Long id, Long requestingUserId, boolean isAdmin);
    ReservationDto createReservation(Long userId, Long roomId, ReservationDto reservationDto, Long currentUserId, boolean isAdmin);
    ReservationDetailDto cancelReservation(Long id, Long userId, boolean isAdmin);
    ReservationDto updateReservationStatus(Long id, ReservationStatus status);
    List<BookingRecord> getBookingArchive();

    // Dynamic filtering and pagination search
    Page<ReservationDto> getReservations(Long userId, ReservationStatus status, LocalDate startDate, LocalDate endDate, Long currentUserId, boolean isAdmin, Pageable pageable);
}
