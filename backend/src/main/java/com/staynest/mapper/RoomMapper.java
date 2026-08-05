package com.staynest.mapper;

import com.staynest.dto.RoomDto;
import com.staynest.entity.Room;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RoomMapper {

    public RoomDto toDto(Room room) {
        if (room == null) {
            return null;
        }
        RoomDto dto = new RoomDto();
        dto.setId(room.getId());
        if (room.getHotel() != null) {
            dto.setHotelId(room.getHotel().getId());
        }
        dto.setType(room.getType());
        dto.setPrice(room.getPrice());
        dto.setCapacity(room.getCapacity());
        dto.setStatus(room.getStatus());
        dto.setCreatedAt(room.getCreatedAt());
        return dto;
    }

    public Room toEntity(RoomDto dto) {
        if (dto == null) {
            return null;
        }
        Room room = new Room();
        room.setId(dto.getId());
        room.setType(dto.getType());
        room.setPrice(dto.getPrice());
        room.setCapacity(dto.getCapacity());
        room.setStatus(dto.getStatus());
        return room;
    }

    public void updateEntity(RoomDto dto, Room entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setType(dto.getType());
        entity.setPrice(dto.getPrice());
        entity.setCapacity(dto.getCapacity());
        entity.setStatus(dto.getStatus());
    }

    public List<RoomDto> toDtoList(List<Room> rooms) {
        if (rooms == null) {
            return null;
        }
        return rooms.stream().map(this::toDto).collect(Collectors.toList());
    }
}
