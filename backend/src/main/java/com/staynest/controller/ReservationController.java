package com.staynest.controller;

import com.staynest.dto.ReservationDetailDto;
import com.staynest.dto.ReservationDto;
import com.staynest.entity.enums.ReservationStatus;
import com.staynest.security.SecurityUtils;
import com.staynest.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<ReservationDto>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReservationDto>> getReservationsByUserId(@PathVariable Long userId) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        if (!SecurityUtils.isAdmin() && !currentUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(reservationService.getReservationsByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDto> getReservationById(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        ReservationDto dto = reservationService.getReservationById(id);
        if (!SecurityUtils.isAdmin() && !dto.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<ReservationDetailDto> getReservationDetails(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        return ResponseEntity.ok(
                reservationService.getReservationDetail(id, userId, SecurityUtils.isAdmin()));
    }

    @PostMapping("/book/user/{userId}/room/{roomId}")
    public ResponseEntity<ReservationDto> createReservation(
            @PathVariable Long userId,
            @PathVariable Long roomId,
            @RequestBody ReservationDto reservationDto) {
        Long currentUserId = SecurityUtils.getCurrentUser().getUser().getId();
        if (!currentUserId.equals(userId) && !SecurityUtils.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return new ResponseEntity<>(
                reservationService.createReservation(userId, roomId, reservationDto),
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationDetailDto> cancelReservation(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        return ResponseEntity.ok(
                reservationService.cancelReservation(id, userId, SecurityUtils.isAdmin()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReservationDto> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatus status) {
        return ResponseEntity.ok(reservationService.updateReservationStatus(id, status));
    }
}
