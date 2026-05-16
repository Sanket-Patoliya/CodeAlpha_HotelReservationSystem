package com.staynest.service;

import com.staynest.dto.ReservationDetailDto;
import com.staynest.dto.ReservationDto;
import com.staynest.entity.Payment;
import com.staynest.entity.Reservation;
import com.staynest.entity.Room;
import com.staynest.entity.User;
import com.staynest.entity.enums.ReservationStatus;
import com.staynest.entity.enums.RoomStatus;
import com.staynest.exception.BadRequestException;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.repository.PaymentRepository;
import com.staynest.repository.ReservationRepository;
import com.staynest.repository.RoomRepository;
import com.staynest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PaymentRepository paymentRepository;
    private final BookingEventService bookingEventService;

    public List<ReservationDto> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ReservationDto> getReservationsByUserId(Long userId) {
        return reservationRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ReservationDto getReservationById(Long id) {
        Reservation reservation = findReservationOrThrow(id);
        return mapToDto(reservation);
    }

    @Transactional(readOnly = true)
    public ReservationDetailDto getReservationDetail(Long id, Long requestingUserId, boolean isAdmin) {
        Reservation reservation = findReservationOrThrow(id);
        if (!isAdmin && !reservation.getUser().getId().equals(requestingUserId)) {
            throw new BadRequestException("You are not allowed to view this booking");
        }
        return mapToDetailDto(reservation);
    }

    @Transactional
    public ReservationDto createReservation(Long userId, Long roomId, ReservationDto reservationDto) {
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
        bookingEventService.record(savedReservation, "CREATED");

        return mapToDto(savedReservation);
    }

    @Transactional
    public ReservationDetailDto cancelReservation(Long id, Long userId, boolean isAdmin) {
        Reservation reservation = findReservationOrThrow(id);

        if (!isAdmin && !reservation.getUser().getId().equals(userId)) {
            throw new BadRequestException("You are not allowed to cancel this booking");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Room room = reservation.getRoom();
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);

        paymentRepository.findByReservationId(reservation.getId()).ifPresent(payment -> {
            if (payment.getStatus() == com.staynest.entity.enums.PaymentStatus.SUCCESS) {
                payment.setStatus(com.staynest.entity.enums.PaymentStatus.REFUNDED);
                paymentRepository.save(payment);
            }
        });

        Reservation updated = reservationRepository.save(reservation);
        bookingEventService.record(updated, "CANCELLED");

        return mapToDetailDto(updated);
    }

    public ReservationDto updateReservationStatus(Long id, ReservationStatus status) {
        Reservation reservation = findReservationOrThrow(id);
        reservation.setStatus(status);

        if (status == ReservationStatus.CANCELLED) {
            Room room = reservation.getRoom();
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
            
            paymentRepository.findByReservationId(reservation.getId()).ifPresent(payment -> {
                if (payment.getStatus() == com.staynest.entity.enums.PaymentStatus.SUCCESS) {
                    payment.setStatus(com.staynest.entity.enums.PaymentStatus.REFUNDED);
                    paymentRepository.save(payment);
                }
            });
            
            bookingEventService.record(reservation, "CANCELLED");
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToDto(updatedReservation);
    }

    private Reservation findReservationOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private ReservationDto mapToDto(Reservation reservation) {
        ReservationDto dto = new ReservationDto();
        dto.setId(reservation.getId());
        dto.setUserId(reservation.getUser().getId());
        dto.setRoomId(reservation.getRoom().getId());
        dto.setCheckInDate(reservation.getCheckInDate());
        dto.setCheckOutDate(reservation.getCheckOutDate());
        dto.setTotalPrice(reservation.getTotalPrice());
        dto.setStatus(reservation.getStatus());
        dto.setCreatedAt(reservation.getCreatedAt());
        dto.setHotelName(reservation.getRoom().getHotel().getName());
        dto.setHotelCity(reservation.getRoom().getHotel().getCity());
        dto.setRoomType(reservation.getRoom().getType());
        return dto;
    }

    private ReservationDetailDto mapToDetailDto(Reservation reservation) {
        ReservationDetailDto dto = new ReservationDetailDto();
        Room room = reservation.getRoom();
        long nights = ChronoUnit.DAYS.between(reservation.getCheckInDate(), reservation.getCheckOutDate());

        dto.setId(reservation.getId());
        dto.setUserId(reservation.getUser().getId());
        dto.setRoomId(room.getId());
        dto.setHotelId(room.getHotel().getId());
        dto.setHotelName(room.getHotel().getName());
        dto.setHotelCity(room.getHotel().getCity());
        dto.setHotelAddress(room.getHotel().getAddress());
        dto.setRoomType(room.getType());
        dto.setRoomCapacity(room.getCapacity());
        dto.setRoomPricePerNight(room.getPrice());
        dto.setCheckInDate(reservation.getCheckInDate());
        dto.setCheckOutDate(reservation.getCheckOutDate());
        dto.setNights(nights);
        dto.setTotalPrice(reservation.getTotalPrice());
        dto.setStatus(reservation.getStatus());
        dto.setCreatedAt(reservation.getCreatedAt());

        paymentRepository.findByReservationId(reservation.getId()).ifPresent(payment -> {
            dto.setPaid(true);
            dto.setTransactionId(payment.getTransactionId());
            dto.setPaymentMethod(payment.getMethod());
            dto.setPaymentStatus(payment.getStatus());
            dto.setPaymentAmount(payment.getAmount());
            dto.setPaymentDate(payment.getPaymentDate());
        });

        return dto;
    }
}
