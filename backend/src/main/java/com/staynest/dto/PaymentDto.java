package com.staynest.dto;

import com.staynest.enums.PaymentMethod;
import com.staynest.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentDto {
    private Long id;

    @NotNull(message = "Reservation ID is required")
    private Long reservationId;

    private String transactionId;

    @NotNull(message = "Payment method is required")
    private PaymentMethod method;

    private BigDecimal amount;
    private PaymentStatus status;
    private LocalDateTime paymentDate;
}
