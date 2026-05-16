package com.staynest.service;

import com.staynest.dto.RoomDto;
import com.staynest.entity.Hotel;
import com.staynest.entity.Room;
import com.staynest.entity.enums.RoomStatus;
import com.staynest.entity.enums.RoomType;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.repository.HotelRepository;
import com.staynest.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    public List<RoomDto> getRoomsByHotelId(Long hotelId) {
        return roomRepository.findByHotelId(hotelId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<RoomDto> getAvailableRoomsByHotelId(Long hotelId, RoomType type) {
        List<Room> rooms = type != null
                ? roomRepository.findByHotelIdAndStatusAndType(hotelId, RoomStatus.AVAILABLE, type)
                : roomRepository.findByHotelIdAndStatus(hotelId, RoomStatus.AVAILABLE);
        return rooms.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public RoomDto getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        return mapToDto(room);
    }

    public RoomDto createRoom(Long hotelId, RoomDto roomDto) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + hotelId));

        Room room = mapToEntity(roomDto);
        room.setHotel(hotel);
        room.setStatus(RoomStatus.AVAILABLE);

        Room savedRoom = roomRepository.save(room);
        return mapToDto(savedRoom);
    }

    public RoomDto updateRoom(Long id, RoomDto roomDto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));

        room.setType(roomDto.getType());
        room.setPrice(roomDto.getPrice());
        room.setCapacity(roomDto.getCapacity());
        room.setStatus(roomDto.getStatus());

        Room updatedRoom = roomRepository.save(room);
        return mapToDto(updatedRoom);
    }

    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        roomRepository.delete(room);
    }

    private RoomDto mapToDto(Room room) {
        RoomDto dto = new RoomDto();
        dto.setId(room.getId());
        dto.setHotelId(room.getHotel().getId());
        dto.setType(room.getType());
        dto.setPrice(room.getPrice());
        dto.setCapacity(room.getCapacity());
        dto.setStatus(room.getStatus());
        dto.setCreatedAt(room.getCreatedAt());
        return dto;
    }

    private Room mapToEntity(RoomDto dto) {
        Room room = new Room();
        room.setType(dto.getType());
        room.setPrice(dto.getPrice());
        room.setCapacity(dto.getCapacity());
        room.setStatus(dto.getStatus());
        return room;
    }
}
