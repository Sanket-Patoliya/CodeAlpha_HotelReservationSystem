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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;

    @Override
    public List<RoomDto> getRoomsByHotelId(Long hotelId) {
        return roomRepository.findByHotelId(hotelId).stream()
                .map(roomMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RoomDto> getAvailableRoomsByHotelId(Long hotelId, RoomType type) {
        List<Room> rooms = type != null
                ? roomRepository.findByHotelIdAndStatusAndType(hotelId, RoomStatus.AVAILABLE, type)
                : roomRepository.findByHotelIdAndStatus(hotelId, RoomStatus.AVAILABLE);
        return rooms.stream().map(roomMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public RoomDto getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        return roomMapper.toDto(room);
    }

    @Override
    public RoomDto createRoom(Long hotelId, RoomDto roomDto) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + hotelId));

        Room room = roomMapper.toEntity(roomDto);
        room.setHotel(hotel);
        room.setStatus(RoomStatus.AVAILABLE);

        Room savedRoom = roomRepository.save(room);
        return roomMapper.toDto(savedRoom);
    }

    @Override
    public RoomDto updateRoom(Long id, RoomDto roomDto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));

        roomMapper.updateEntity(roomDto, room);

        Room updatedRoom = roomRepository.save(room);
        return roomMapper.toDto(updatedRoom);
    }

    @Override
    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        roomRepository.delete(room);
    }
}
