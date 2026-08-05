package com.staynest.service;

import com.staynest.dto.HotelDto;
import com.staynest.enums.RoomType;

import java.util.List;

public interface HotelService {
    List<HotelDto> getAllHotels();
    List<HotelDto> searchHotels(String city, RoomType roomType);
    HotelDto getHotelById(Long id);
    HotelDto createHotel(HotelDto hotelDto);
    HotelDto updateHotel(Long id, HotelDto hotelDto);
    void deleteHotel(Long id);
}
