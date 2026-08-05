package com.staynest.service;

import com.staynest.dto.RoomDto;
import com.staynest.enums.RoomType;

import java.util.List;

public interface RoomService {
    List<RoomDto> getRoomsByHotelId(Long hotelId);
    List<RoomDto> getAvailableRoomsByHotelId(Long hotelId, RoomType type);
    RoomDto getRoomById(Long id);
    RoomDto createRoom(Long hotelId, RoomDto roomDto);
    RoomDto updateRoom(Long id, RoomDto roomDto);
    void deleteRoom(Long id);
}
