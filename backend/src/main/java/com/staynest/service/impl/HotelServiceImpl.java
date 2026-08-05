package com.staynest.service.impl;

import com.staynest.dto.HotelDto;
import com.staynest.entity.Hotel;
import com.staynest.enums.RoomStatus;
import com.staynest.enums.RoomType;
import com.staynest.exception.ResourceNotFoundException;
import com.staynest.mapper.HotelMapper;
import com.staynest.repository.HotelRepository;
import com.staynest.repository.RoomRepository;
import com.staynest.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final HotelMapper hotelMapper;

    @Override
    public List<HotelDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<HotelDto> searchHotels(String city, RoomType roomType) {
        List<Hotel> hotels = StringUtils.hasText(city)
                ? hotelRepository.findByCityContainingIgnoreCase(city)
                : hotelRepository.findAll();

        if (roomType == null) {
            return hotels.stream().map(hotelMapper::toDto).collect(Collectors.toList());
        }

        return hotels.stream()
                .filter(h -> roomRepository.existsByHotelIdAndStatusAndType(
                        h.getId(), RoomStatus.AVAILABLE, roomType))
                .map(hotelMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public HotelDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        return hotelMapper.toDto(hotel);
    }

    @Override
    public HotelDto createHotel(HotelDto hotelDto) {
        Hotel hotel = hotelMapper.toEntity(hotelDto);
        Hotel savedHotel = hotelRepository.save(hotel);
        return hotelMapper.toDto(savedHotel);
    }

    @Override
    public HotelDto updateHotel(Long id, HotelDto hotelDto) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));

        hotelMapper.updateEntity(hotelDto, hotel);

        Hotel updatedHotel = hotelRepository.save(hotel);
        return hotelMapper.toDto(updatedHotel);
    }

    @Override
    public void deleteHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        hotelRepository.delete(hotel);
    }
}
