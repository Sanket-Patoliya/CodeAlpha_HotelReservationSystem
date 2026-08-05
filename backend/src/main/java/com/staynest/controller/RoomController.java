package com.staynest.controller;

import com.staynest.dto.RoomDto;
import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import com.staynest.response.ApiResponse;
import com.staynest.service.RoomService;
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

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "Endpoints for viewing and managing hotel rooms")
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    @Operation(summary = "Get/Filter rooms", description = "Retrieves a page of rooms using optional hotelId, roomType, and status filters.")
    public ResponseEntity<ApiResponse<Page<RoomDto>>> getAllRooms(
            @RequestParam(required = false) Long hotelId,
            @RequestParam(required = false) RoomType type,
            @RequestParam(required = false) RoomStatus status,
            @PageableDefault(size = 100, sort = "id") Pageable pageable) {
        Page<RoomDto> roomPage = roomService.getRooms(hotelId, type, status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Rooms loaded successfully", roomPage, HttpStatus.OK.value()));
    }

    @GetMapping("/hotel/{hotelId}")
    @Operation(summary = "Get rooms by Hotel ID", description = "Retrieves all rooms associated with a specific hotel.")
    public ResponseEntity<ApiResponse<List<RoomDto>>> getRoomsByHotelId(@PathVariable Long hotelId) {
        List<RoomDto> rooms = roomService.getRoomsByHotelId(hotelId);
        return ResponseEntity.ok(ApiResponse.success("Rooms loaded successfully", rooms, HttpStatus.OK.value()));
    }

    @GetMapping("/hotel/{hotelId}/available")
    @Operation(summary = "Get available rooms", description = "Retrieves available rooms under a specific hotel, optionally filtered by room type.")
    public ResponseEntity<ApiResponse<List<RoomDto>>> getAvailableRoomsByHotelId(
            @PathVariable Long hotelId,
            @RequestParam(required = false) RoomType type) {
        List<RoomDto> rooms = roomService.getAvailableRoomsByHotelId(hotelId, type);
        return ResponseEntity.ok(ApiResponse.success("Available rooms loaded successfully", rooms, HttpStatus.OK.value()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID", description = "Retrieves detailed information of a room by its unique identifier.")
    public ResponseEntity<ApiResponse<RoomDto>> getRoomById(@PathVariable Long id) {
        RoomDto room = roomService.getRoomById(id);
        return ResponseEntity.ok(ApiResponse.success("Room details loaded successfully", room, HttpStatus.OK.value()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/hotel/{hotelId}")
    @Operation(summary = "Create room", description = "ADMIN ONLY. Creates a new room under a specific hotel.")
    public ResponseEntity<ApiResponse<RoomDto>> createRoom(@PathVariable Long hotelId, @Valid @RequestBody RoomDto roomDto) {
        RoomDto created = roomService.createRoom(hotelId, roomDto);
        return new ResponseEntity<>(ApiResponse.success("Room created successfully", created, HttpStatus.CREATED.value()), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Update room", description = "ADMIN ONLY. Updates existing room properties.")
    public ResponseEntity<ApiResponse<RoomDto>> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomDto roomDto) {
        RoomDto updated = roomService.updateRoom(id, roomDto);
        return ResponseEntity.ok(ApiResponse.success("Room updated successfully", updated, HttpStatus.OK.value()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete room", description = "ADMIN ONLY. Removes a room by ID.")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success("Room deleted successfully", null, HttpStatus.OK.value()));
    }
}
