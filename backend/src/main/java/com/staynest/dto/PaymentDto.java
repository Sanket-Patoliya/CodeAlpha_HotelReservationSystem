package com.staynest.dto;

import com.staynest.entity.enums.PaymentMethod;
import com.staynest.entity.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentDto {
    private Long id;
    private Long reservationId;
    private String transactionId;
    private PaymentMethod method;
    private BigDecimal amount;
    private PaymentStatus status;
    private LocalDateTime paymentDate;
}
