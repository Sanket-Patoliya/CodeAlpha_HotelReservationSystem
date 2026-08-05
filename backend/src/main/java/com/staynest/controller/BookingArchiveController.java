package com.staynest.controller;

import com.staynest.dto.BookingRecord;
import com.staynest.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes booking event log (JSON) for audit / assignment demo.
 */
@RestController
@RequestMapping("/api/bookings/archive")
@RequiredArgsConstructor
public class BookingArchiveController {

    private final ReservationService reservationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<BookingRecord> getFileBookingLog() {
        return reservationService.getBookingArchive();
    }
}
