package com.staynest.service;

import com.staynest.dto.PaymentDto;
import com.staynest.entity.Payment;
import com.staynest.entity.Reservation;
import com.staynest.entity.enums.PaymentStatus;
import com.staynest.entity.enums.ReservationStatus;
import com.staynest.exception.BadRequestException;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.repository.PaymentRepository;
import com.staynest.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final BookingEventService bookingEventService;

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
        bookingEventService.record(reservation, "PAID");

        return mapToDto(savedPayment);
    }

    public PaymentDto getPaymentByReservationId(Long reservationId) {
        Payment payment = paymentRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for reservation: " + reservationId));
        return mapToDto(payment);
    }

    private PaymentDto mapToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setReservationId(payment.getReservation().getId());
        dto.setTransactionId(payment.getTransactionId());
        dto.setMethod(payment.getMethod());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setPaymentDate(payment.getPaymentDate());
        return dto;
    }
}
