package com.staynest.mapper;

import com.staynest.dto.PaymentDto;
import com.staynest.entity.Payment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PaymentMapper {

    public PaymentDto toDto(Payment payment) {
        if (payment == null) {
            return null;
        }
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        if (payment.getReservation() != null) {
            dto.setReservationId(payment.getReservation().getId());
        }
        dto.setTransactionId(payment.getTransactionId());
        dto.setMethod(payment.getMethod());
        dto.setAmount(payment.getAmount());
        dto.setStatus(payment.getStatus());
        dto.setPaymentDate(payment.getPaymentDate());
        return dto;
    }

    public Payment toEntity(PaymentDto dto) {
        if (dto == null) {
            return null;
        }
        Payment payment = new Payment();
        payment.setId(dto.getId());
        payment.setTransactionId(dto.getTransactionId());
        payment.setMethod(dto.getMethod());
        payment.setAmount(dto.getAmount());
        payment.setStatus(dto.getStatus());
        payment.setPaymentDate(dto.getPaymentDate());
        return payment;
    }

    public void updateEntity(PaymentDto dto, Payment entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setTransactionId(dto.getTransactionId());
        entity.setMethod(dto.getMethod());
        entity.setAmount(dto.getAmount());
        entity.setStatus(dto.getStatus());
        entity.setPaymentDate(dto.getPaymentDate());
    }

    public List<PaymentDto> toDtoList(List<Payment> payments) {
        if (payments == null) {
            return null;
        }
        return payments.stream().map(this::toDto).collect(Collectors.toList());
    }
}
