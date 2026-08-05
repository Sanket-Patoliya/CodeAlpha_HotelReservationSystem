package com.staynest.service.impl;

import com.staynest.dto.ReservationDetailDto;
import com.staynest.dto.ReservationDto;
import com.staynest.entity.Payment;
import com.staynest.entity.Reservation;
import com.staynest.entity.Room;
import com.staynest.entity.User;
import com.staynest.enums.ReservationStatus;
import com.staynest.enums.RoomStatus;
import com.staynest.enums.PaymentStatus;
import com.staynest.exception.BadRequestException;
import com.staynest.exception.ForbiddenException;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.mapper.ReservationMapper;
import com.staynest.repository.PaymentRepository;
import com.staynest.repository.ReservationRepository;
import com.staynest.repository.RoomRepository;
import com.staynest.repository.UserRepository;
import com.staynest.dto.BookingRecord;
import com.staynest.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public List<ReservationDto> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservationDto> getReservationsByUserId(Long userId, Long currentUserId, boolean isAdmin) {
        if (!isAdmin && !currentUserId.equals(userId)) {
            throw new ForbiddenException("You are not allowed to view these bookings");
        }
        return reservationRepository.findByUserId(userId).stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReservationDto getReservationById(Long id, Long currentUserId, boolean isAdmin) {
        Reservation reservation = findReservationOrThrow(id);
        if (!isAdmin && !reservation.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You are not allowed to view this booking");
        }
        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDetailDto getReservationDetail(Long id, Long requestingUserId, boolean isAdmin) {
        Reservation reservation = findReservationOrThrow(id);
        if (!isAdmin && !reservation.getUser().getId().equals(requestingUserId)) {
            throw new ForbiddenException("You are not allowed to view this booking");
        }
        Payment payment = paymentRepository.findByReservationId(reservation.getId()).orElse(null);
        return reservationMapper.toDetailDto(reservation, payment);
    }

    @Override
    @Transactional
    public ReservationDto createReservation(Long userId, Long roomId, ReservationDto reservationDto, Long currentUserId, boolean isAdmin) {
        if (!isAdmin && !currentUserId.equals(userId)) {
            throw new ForbiddenException("You are not allowed to create a booking for another user");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        if (room.getStatus() != RoomStatus.AVAILABLE) {
            throw new BadRequestException("Room is not available for booking");
        }

        long days = ChronoUnit.DAYS.between(reservationDto.getCheckInDate(), reservationDto.getCheckOutDate());
        if (days <= 0) {
            throw new BadRequestException("Check-out date must be after check-in date");
        }

        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(days));

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setCheckInDate(reservationDto.getCheckInDate());
        reservation.setCheckOutDate(reservationDto.getCheckOutDate());
        reservation.setTotalPrice(totalPrice);
        reservation.setStatus(ReservationStatus.PENDING);

        room.setStatus(RoomStatus.BOOKED);
        roomRepository.save(room);

        Reservation savedReservation = reservationRepository.save(reservation);

        return reservationMapper.toDto(savedReservation);
    }

    @Override
    @Transactional
    public ReservationDetailDto cancelReservation(Long id, Long userId, boolean isAdmin) {
        Reservation reservation = findReservationOrThrow(id);

        if (!isAdmin && !reservation.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You are not allowed to cancel this booking");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Room room = reservation.getRoom();
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);

        paymentRepository.findByReservationId(reservation.getId()).ifPresent(payment -> {
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                payment.setStatus(PaymentStatus.REFUNDED);
                paymentRepository.save(payment);
            }
        });

        Reservation updated = reservationRepository.save(reservation);

        Payment payment = paymentRepository.findByReservationId(updated.getId()).orElse(null);
        return reservationMapper.toDetailDto(updated, payment);
    }

    @Override
    @Transactional
    public ReservationDto updateReservationStatus(Long id, ReservationStatus status) {
        Reservation reservation = findReservationOrThrow(id);
        reservation.setStatus(status);

        if (status == ReservationStatus.CANCELLED) {
            Room room = reservation.getRoom();
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
            
            paymentRepository.findByReservationId(reservation.getId()).ifPresent(payment -> {
                if (payment.getStatus() == PaymentStatus.SUCCESS) {
                    payment.setStatus(PaymentStatus.REFUNDED);
                    paymentRepository.save(payment);
                }
            });
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return reservationMapper.toDto(updatedReservation);
    }

    @Override
    public List<BookingRecord> getBookingArchive() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toBookingRecord)
                .collect(Collectors.toList());
    }

    private Reservation findReservationOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }
}
