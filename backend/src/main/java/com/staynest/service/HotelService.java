package com.staynest.service;

import com.staynest.dto.HotelDto;
import com.staynest.entity.Hotel;
import com.staynest.entity.enums.RoomStatus;
import com.staynest.entity.enums.RoomType;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.repository.HotelRepository;
import com.staynest.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public List<HotelDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<HotelDto> searchHotels(String city, RoomType roomType) {
        List<Hotel> hotels = StringUtils.hasText(city)
                ? hotelRepository.findByCityContainingIgnoreCase(city)
                : hotelRepository.findAll();

        if (roomType == null) {
            return hotels.stream().map(this::mapToDto).collect(Collectors.toList());
        }

        return hotels.stream()
                .filter(h -> roomRepository.existsByHotelIdAndStatusAndType(
                        h.getId(), RoomStatus.AVAILABLE, roomType))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public HotelDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        return mapToDto(hotel);
    }

    public HotelDto createHotel(HotelDto hotelDto) {
        Hotel hotel = mapToEntity(hotelDto);
        Hotel savedHotel = hotelRepository.save(hotel);
        return mapToDto(savedHotel);
    }

    public HotelDto updateHotel(Long id, HotelDto hotelDto) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));

        hotel.setName(hotelDto.getName());
        hotel.setDescription(hotelDto.getDescription());
        hotel.setCity(hotelDto.getCity());
        hotel.setAddress(hotelDto.getAddress());
        hotel.setRating(hotelDto.getRating());
        hotel.setImageUrl(hotelDto.getImageUrl());

        Hotel updatedHotel = hotelRepository.save(hotel);
        return mapToDto(updatedHotel);
    }

    public void deleteHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        hotelRepository.delete(hotel);
    }

    private HotelDto mapToDto(Hotel hotel) {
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

    private Hotel mapToEntity(HotelDto dto) {
        Hotel hotel = new Hotel();
        hotel.setName(dto.getName());
        hotel.setDescription(dto.getDescription());
        hotel.setCity(dto.getCity());
        hotel.setAddress(dto.getAddress());
        hotel.setRating(dto.getRating());
        hotel.setImageUrl(dto.getImageUrl());
        return hotel;
    }
}
