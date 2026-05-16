package com.staynest.controller;

import com.staynest.storage.BookingDataStore;
import com.staynest.storage.BookingRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes file-backed booking event log (JSON) for audit / assignment demo.
 */
@RestController
@RequestMapping("/api/bookings/archive")
@RequiredArgsConstructor
public class BookingArchiveController {

    private final BookingDataStore bookingDataStore;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<BookingRecord> getFileBookingLog() {
        return bookingDataStore.loadAllEvents();
    }
}
