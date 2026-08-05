package com.staynest.controller;

import com.staynest.dto.HotelDto;
import com.staynest.enums.RoomType;
import com.staynest.response.ApiResponse;
import com.staynest.service.HotelService;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
@Tag(name = "Hotel Management", description = "Endpoints for viewing, searching, and managing hotels")
public class HotelController {

    private final HotelService hotelService;

    @GetMapping
    @Operation(summary = "Get/Filter hotels", description = "Retrieves a page of hotels using search keywords, city, price range, and rating filters.")
    public ResponseEntity<ApiResponse<Page<HotelDto>>> getAllHotels(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minRating,
            @PageableDefault(size = 100, sort = "id") Pageable pageable) {
        Page<HotelDto> hotelPage = hotelService.getHotels(search, city, minPrice, maxPrice, minRating, pageable);
        return ResponseEntity.ok(ApiResponse.success("Hotels loaded successfully", hotelPage, HttpStatus.OK.value()));
    }

    @GetMapping("/search")
    @Operation(summary = "Search hotels by availability", description = "Finds hotels by city and checks room type availability.")
    public ResponseEntity<ApiResponse<List<HotelDto>>> searchHotels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) RoomType roomType) {
        List<HotelDto> hotels = hotelService.searchHotels(city, roomType);
        return ResponseEntity.ok(ApiResponse.success("Search completed successfully", hotels, HttpStatus.OK.value()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Retrieves detailed information of a hotel by its unique identifier.")
    public ResponseEntity<ApiResponse<HotelDto>> getHotelById(@PathVariable Long id) {
        HotelDto hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(ApiResponse.success("Hotel details loaded successfully", hotel, HttpStatus.OK.value()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Create hotel", description = "ADMIN ONLY. Creates a new hotel profile.")
    public ResponseEntity<ApiResponse<HotelDto>> createHotel(@Valid @RequestBody HotelDto hotelDto) {
        HotelDto created = hotelService.createHotel(hotelDto);
        return new ResponseEntity<>(ApiResponse.success("Hotel created successfully", created, HttpStatus.CREATED.value()), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Update hotel", description = "ADMIN ONLY. Updates existing hotel profile.")
    public ResponseEntity<ApiResponse<HotelDto>> updateHotel(@PathVariable Long id, @Valid @RequestBody HotelDto hotelDto) {
        HotelDto updated = hotelService.updateHotel(id, hotelDto);
        return ResponseEntity.ok(ApiResponse.success("Hotel updated successfully", updated, HttpStatus.OK.value()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete hotel", description = "ADMIN ONLY. Removes hotel profile.")
    public ResponseEntity<ApiResponse<Void>> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.ok(ApiResponse.success("Hotel deleted successfully", null, HttpStatus.OK.value()));
    }
}
