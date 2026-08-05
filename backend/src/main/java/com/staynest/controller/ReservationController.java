package com.staynest.controller;

import com.staynest.dto.ReservationDetailDto;
import com.staynest.dto.ReservationDto;
import com.staynest.enums.ReservationStatus;
import com.staynest.response.ApiResponse;
import com.staynest.security.SecurityUtils;
import com.staynest.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservation Management", description = "Endpoints for creating and managing hotel room reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Get/Filter reservations", description = "ADMIN ONLY. Retrieves a page of reservations with optional filters for user, status, and date ranges.")
    public ResponseEntity<ApiResponse<Page<ReservationDto>>> getAllReservations(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(size = 100, sort = "id") Pageable pageable) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        Page<ReservationDto> page = reservationService.getReservations(userId, status, startDate, endDate, currentUserId, isAdmin, pageable);
        return ResponseEntity.ok(ApiResponse.success("Reservations loaded successfully", page, HttpStatus.OK.value()));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get reservations by User ID", description = "Retrieves all reservations for a specific user. Access restricted to the user themselves or administrators.")
    public ResponseEntity<ApiResponse<List<ReservationDto>>> getReservationsByUserId(@PathVariable Long userId) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        List<ReservationDto> list = reservationService.getReservationsByUserId(userId, currentUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Reservations loaded successfully", list, HttpStatus.OK.value()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get reservation by ID", description = "Retrieves a specific reservation by its unique identifier. Restricted to reservation owner or admins.")
    public ResponseEntity<ApiResponse<ReservationDto>> getReservationById(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        ReservationDto dto = reservationService.getReservationById(id, currentUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Reservation details loaded successfully", dto, HttpStatus.OK.value()));
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "Get reservation details", description = "Retrieves advanced details of a booking, including payment summaries. Restricted to owner or admins.")
    public ResponseEntity<ApiResponse<ReservationDetailDto>> getReservationDetails(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        ReservationDetailDto detail = reservationService.getReservationDetail(id, userId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Reservation details loaded successfully", detail, HttpStatus.OK.value()));
    }

    @PostMapping("/book/user/{userId}/room/{roomId}")
    @Operation(summary = "Create reservation", description = "Books a room for a user. Validates dates and capacity.")
    public ResponseEntity<ApiResponse<ReservationDto>> createReservation(
            @PathVariable Long userId,
            @PathVariable Long roomId,
            @Valid @RequestBody ReservationDto reservationDto) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        ReservationDto created = reservationService.createReservation(userId, roomId, reservationDto, currentUserId, isAdmin);
        return new ResponseEntity<>(ApiResponse.success("Room booked successfully", created, HttpStatus.CREATED.value()), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel reservation", description = "Cancels an active reservation and triggers payment refunds if paid. Restricted to owner or admins.")
    public ResponseEntity<ApiResponse<ReservationDetailDto>> cancelReservation(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        ReservationDetailDto cancelled = reservationService.cancelReservation(id, userId, isAdmin);
        return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", cancelled, HttpStatus.OK.value()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update reservation status", description = "ADMIN ONLY. Force-updates status of a reservation.")
    public ResponseEntity<ApiResponse<ReservationDto>> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatus status) {
        ReservationDto updated = reservationService.updateReservationStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Reservation status updated successfully", updated, HttpStatus.OK.value()));
    }
}
