package com.staynest.service;

import com.staynest.dto.PaymentDto;

public interface PaymentService {
    PaymentDto processPayment(PaymentDto paymentDto);
    PaymentDto getPaymentByReservationId(Long reservationId);
}
