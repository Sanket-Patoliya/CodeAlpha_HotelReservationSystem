package com.staynest.controller;

import com.staynest.dto.PaymentDto;
import com.staynest.response.ApiResponse;
import com.staynest.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "Endpoints for simulating payment processing and tracking transactions")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Process payment", description = "Simulates processing a payment transaction for an active reservation.")
    public ResponseEntity<ApiResponse<PaymentDto>> processPayment(@Valid @RequestBody PaymentDto paymentDto) {
        PaymentDto processed = paymentService.processPayment(paymentDto);
        return new ResponseEntity<>(ApiResponse.success("Payment processed successfully", processed, HttpStatus.CREATED.value()), HttpStatus.CREATED);
    }

    @GetMapping("/reservation/{reservationId}")
    @Operation(summary = "Get payment by Reservation ID", description = "Retrieves payment transaction details associated with a reservation.")
    public ResponseEntity<ApiResponse<PaymentDto>> getPaymentByReservationId(@PathVariable Long reservationId) {
        PaymentDto payment = paymentService.getPaymentByReservationId(reservationId);
        return ResponseEntity.ok(ApiResponse.success("Payment details loaded successfully", payment, HttpStatus.OK.value()));
    }
}
