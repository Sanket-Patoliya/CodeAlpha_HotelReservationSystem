package com.staynest.controller;

import com.staynest.dto.BookingRecord;
import com.staynest.response.ApiResponse;
import com.staynest.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings/archive")
@RequiredArgsConstructor
@Tag(name = "Booking Event Archive", description = "Endpoints for loading audit event logs of reservation transitions")
public class BookingArchiveController {

    private final ReservationService reservationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Get audit logs", description = "ADMIN ONLY. Loads all reservation events from database single source of truth.")
    public ResponseEntity<ApiResponse<List<BookingRecord>>> getFileBookingLog() {
        List<BookingRecord> logs = reservationService.getBookingArchive();
        return ResponseEntity.ok(ApiResponse.success("Audit records loaded successfully", logs, HttpStatus.OK.value()));
    }
}
