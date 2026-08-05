package com.staynest.service;

import com.staynest.dto.RoomDto;
import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoomService {
    List<RoomDto> getRoomsByHotelId(Long hotelId);
    List<RoomDto> getAvailableRoomsByHotelId(Long hotelId, RoomType type);
    RoomDto getRoomById(Long id);
    RoomDto createRoom(Long hotelId, RoomDto roomDto);
    RoomDto updateRoom(Long id, RoomDto roomDto);
    void deleteRoom(Long id);

    // Dynamic filtering and pagination search
    Page<RoomDto> getRooms(Long hotelId, RoomType type, RoomStatus status, Pageable pageable);
}
