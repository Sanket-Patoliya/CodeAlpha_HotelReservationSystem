package com.staynest.service.impl;

import com.staynest.dto.PaymentDto;
import com.staynest.entity.Payment;
import com.staynest.entity.Reservation;
import com.staynest.enums.PaymentStatus;
import com.staynest.enums.ReservationStatus;
import com.staynest.exception.BadRequestException;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.mapper.PaymentMapper;
import com.staynest.repository.PaymentRepository;
import com.staynest.repository.ReservationRepository;
import com.staynest.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentDto processPayment(PaymentDto paymentDto) {
        Reservation reservation = reservationRepository.findById(paymentDto.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (paymentRepository.findByReservationId(reservation.getId()).isPresent()) {
            throw new BadRequestException("Payment already processed for this reservation");
        }

        // Simulate payment processing
        Payment payment = new Payment();
        payment.setReservation(reservation);
        payment.setTransactionId(UUID.randomUUID().toString()); // Mock Transaction ID
        payment.setMethod(paymentDto.getMethod());
        payment.setAmount(reservation.getTotalPrice());
        payment.setStatus(PaymentStatus.SUCCESS); // Assume success in simulation
        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);

        return paymentMapper.toDto(savedPayment);
    }

    @Override
    public PaymentDto getPaymentByReservationId(Long reservationId) {
        Payment payment = paymentRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for reservation: " + reservationId));
        return paymentMapper.toDto(payment);
    }
}
