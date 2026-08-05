package com.staynest.service.impl;

import com.staynest.dto.BookingRecord;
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
import com.staynest.service.ReservationService;
import com.staynest.specification.ReservationSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public List<ReservationDto> getAllReservations() {
        log.info("Fetching all reservations");
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservationDto> getReservationsByUserId(Long userId, Long currentUserId, boolean isAdmin) {
        log.info("Fetching reservations for userId={} (requestingUserId={}, isAdmin={})", userId, currentUserId, isAdmin);
        if (!isAdmin && !currentUserId.equals(userId)) {
            log.error("Forbidden access to user bookings: requestingUserId={} tried accessing userId={}", currentUserId, userId);
            throw new ForbiddenException("You are not allowed to view these bookings");
        }
        return reservationRepository.findByUserId(userId).stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReservationDto> getReservations(Long userId, ReservationStatus status, LocalDate startDate, LocalDate endDate, Long currentUserId, boolean isAdmin, Pageable pageable) {
        log.info("Fetching filtered page of reservations: userId={}, status={}, startDate={}, endDate={}, requestingUserId={}, isAdmin={}, pageable={}",
                userId, status, startDate, endDate, currentUserId, isAdmin, pageable);
        if (!isAdmin && !currentUserId.equals(userId)) {
            log.error("Forbidden access to user bookings: requestingUserId={} tried accessing userId={}", currentUserId, userId);
            throw new ForbiddenException("You are not allowed to view these bookings");
        }
        return reservationRepository.findAll(ReservationSpecification.filterReservations(userId, status, startDate, endDate), pageable)
                .map(reservationMapper::toDto);
    }

    @Override
    public ReservationDto getReservationById(Long id, Long currentUserId, boolean isAdmin) {
        log.info("Fetching reservation by id={} (requestingUserId={}, isAdmin={})", id, currentUserId, isAdmin);
        Reservation reservation = findReservationOrThrow(id);
        if (!isAdmin && !reservation.getUser().getId().equals(currentUserId)) {
            log.error("Forbidden access to booking details: requestingUserId={} tried accessing booking owned by userId={}", currentUserId, reservation.getUser().getId());
            throw new ForbiddenException("You are not allowed to view this booking");
        }
        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDetailDto getReservationDetail(Long id, Long requestingUserId, boolean isAdmin) {
        log.info("Fetching reservation detail for id={} (requestingUserId={}, isAdmin={})", id, requestingUserId, isAdmin);
        Reservation reservation = findReservationOrThrow(id);
        if (!isAdmin && !reservation.getUser().getId().equals(requestingUserId)) {
            log.error("Forbidden access to booking details: requestingUserId={} tried accessing booking owned by userId={}", requestingUserId, reservation.getUser().getId());
            throw new ForbiddenException("You are not allowed to view this booking");
        }
        Payment payment = paymentRepository.findByReservationId(reservation.getId()).orElse(null);
        return reservationMapper.toDetailDto(reservation, payment);
    }

    @Override
    @Transactional
    public ReservationDto createReservation(Long userId, Long roomId, ReservationDto reservationDto, Long currentUserId, boolean isAdmin) {
        log.info("Creating booking for userId={} and roomId={} (requestingUserId={}, isAdmin={})", userId, roomId, currentUserId, isAdmin);
        if (!isAdmin && !currentUserId.equals(userId)) {
            log.error("Forbidden check: requestingUserId={} cannot create booking for userId={}", currentUserId, userId);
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
        log.info("Successfully created reservation with id={}", savedReservation.getId());
        return reservationMapper.toDto(savedReservation);
    }

    @Override
    @Transactional
    public ReservationDetailDto cancelReservation(Long id, Long userId, boolean isAdmin) {
        log.info("Cancelling booking for id={} (requestingUserId={}, isAdmin={})", id, userId, isAdmin);
        Reservation reservation = findReservationOrThrow(id);

        if (!isAdmin && !reservation.getUser().getId().equals(userId)) {
            log.error("Forbidden cancel: requestingUserId={} tried cancelling booking owned by userId={}", userId, reservation.getUser().getId());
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
        log.info("Successfully cancelled reservation with id={}", updated.getId());

        Payment payment = paymentRepository.findByReservationId(updated.getId()).orElse(null);
        return reservationMapper.toDetailDto(updated, payment);
    }

    @Override
    @Transactional
    public ReservationDto updateReservationStatus(Long id, ReservationStatus status) {
        log.info("Admin status update for reservation id={} to status={}", id, status);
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
        log.info("Fetching audit event logs archive");
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toBookingRecord)
                .collect(Collectors.toList());
    }

    private Reservation findReservationOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }
}
