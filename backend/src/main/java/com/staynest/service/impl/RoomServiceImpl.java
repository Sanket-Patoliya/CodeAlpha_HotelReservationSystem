package com.staynest.service.impl;

import com.staynest.dto.RoomDto;
import com.staynest.entity.Hotel;
import com.staynest.entity.Room;
import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.mapper.RoomMapper;
import com.staynest.repository.HotelRepository;
import com.staynest.repository.RoomRepository;
import com.staynest.service.RoomService;
import com.staynest.specification.RoomSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;

    @Override
    public List<RoomDto> getRoomsByHotelId(Long hotelId) {
        log.info("Fetching all rooms for hotelId={}", hotelId);
        return roomRepository.findByHotelId(hotelId).stream()
                .map(roomMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomDto> getAvailableRoomsByHotelId(Long hotelId, RoomType type) {
        log.info("Fetching available rooms for hotelId={} and type={}", hotelId, type);
        List<Room> rooms = type != null
                ? roomRepository.findByHotelIdAndStatusAndType(hotelId, RoomStatus.AVAILABLE, type)
                : roomRepository.findByHotelIdAndStatus(hotelId, RoomStatus.AVAILABLE);
        return rooms.stream().map(roomMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public Page<RoomDto> getRooms(Long hotelId, RoomType type, RoomStatus status, Pageable pageable) {
        log.info("Fetching filtered page of rooms: hotelId={}, type={}, status={}, pageable={}",
                hotelId, type, status, pageable);
        return roomRepository.findAll(RoomSpecification.filterRooms(hotelId, type, status), pageable)
                .map(roomMapper::toDto);
    }

    @Override
    public RoomDto getRoomById(Long id) {
        log.info("Fetching room by id={}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Room not found with id={}", id);
                    return new ResourceNotFoundException("Room not found with id: " + id);
                });
        return roomMapper.toDto(room);
    }

    @Override
    public RoomDto createRoom(Long hotelId, RoomDto roomDto) {
        log.info("Creating room for hotelId={}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> {
                    log.error("Hotel not found for room creation with hotelId={}", hotelId);
                    return new ResourceNotFoundException("Hotel not found with id: " + hotelId);
                });

        Room room = roomMapper.toEntity(roomDto);
        room.setHotel(hotel);
        room.setStatus(RoomStatus.AVAILABLE);

        Room savedRoom = roomRepository.save(room);
        return roomMapper.toDto(savedRoom);
    }

    @Override
    public RoomDto updateRoom(Long id, RoomDto roomDto) {
        log.info("Updating room with id={}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Room not found for update with id={}", id);
                    return new ResourceNotFoundException("Room not found with id: " + id);
                });

        roomMapper.updateEntity(roomDto, room);
        Room updatedRoom = roomRepository.save(room);
        return roomMapper.toDto(updatedRoom);
    }

    @Override
    public void deleteRoom(Long id) {
        log.info("Deleting room with id={}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Room not found for deletion with id={}", id);
                    return new ResourceNotFoundException("Room not found with id: " + id);
                });
        roomRepository.delete(room);
    }
}
