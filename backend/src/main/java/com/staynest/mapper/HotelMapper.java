package com.staynest.mapper;

import com.staynest.dto.HotelDto;
import com.staynest.entity.Hotel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class HotelMapper {

    public HotelDto toDto(Hotel hotel) {
        if (hotel == null) {
            return null;
        }
        HotelDto dto = new HotelDto();
        dto.setId(hotel.getId());
        dto.setName(hotel.getName());
        dto.setDescription(hotel.getDescription());
        dto.setCity(hotel.getCity());
        dto.setAddress(hotel.getAddress());
        dto.setRating(hotel.getRating());
        dto.setImageUrl(hotel.getImageUrl());
        dto.setCreatedAt(hotel.getCreatedAt());
        return dto;
    }

    public Hotel toEntity(HotelDto dto) {
        if (dto == null) {
            return null;
        }
        Hotel hotel = new Hotel();
        hotel.setId(dto.getId());
        hotel.setName(dto.getName());
        hotel.setDescription(dto.getDescription());
        hotel.setCity(dto.getCity());
        hotel.setAddress(dto.getAddress());
        hotel.setRating(dto.getRating());
        hotel.setImageUrl(dto.getImageUrl());
        return hotel;
    }

    public void updateEntity(HotelDto dto, Hotel entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setCity(dto.getCity());
        entity.setAddress(dto.getAddress());
        entity.setRating(dto.getRating());
        entity.setImageUrl(dto.getImageUrl());
    }

    public List<HotelDto> toDtoList(List<Hotel> hotels) {
        if (hotels == null) {
            return null;
        }
        return hotels.stream().map(this::toDto).collect(Collectors.toList());
    }
}
