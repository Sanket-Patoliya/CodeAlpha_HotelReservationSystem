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
import com.staynest.specification.HotelSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final HotelMapper hotelMapper;

    @Override
    public List<HotelDto> getAllHotels() {
        log.info("Fetching all hotels");
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<HotelDto> searchHotels(String city, RoomType roomType) {
        log.info("Searching hotels for city={} and roomType={}", city, roomType);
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
    public Page<HotelDto> getHotels(String search, String city, BigDecimal minPrice, BigDecimal maxPrice, Double minRating, Pageable pageable) {
        log.info("Fetching filtered page of hotels: search={}, city={}, minPrice={}, maxPrice={}, minRating={}, pageable={}",
                search, city, minPrice, maxPrice, minRating, pageable);
        return hotelRepository.findAll(HotelSpecification.filterHotels(search, city, minPrice, maxPrice, minRating), pageable)
                .map(hotelMapper::toDto);
    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("Fetching hotel by id={}", id);
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Hotel not found with id={}", id);
                    return new ResourceNotFoundException("Hotel not found with id: " + id);
                });
        return hotelMapper.toDto(hotel);
    }

    @Override
    public HotelDto createHotel(HotelDto hotelDto) {
        log.info("Creating new hotel with name={}", hotelDto.getName());
        Hotel hotel = hotelMapper.toEntity(hotelDto);
        Hotel savedHotel = hotelRepository.save(hotel);
        return hotelMapper.toDto(savedHotel);
    }

    @Override
    public HotelDto updateHotel(Long id, HotelDto hotelDto) {
        log.info("Updating hotel with id={}", id);
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Hotel not found for update with id={}", id);
                    return new ResourceNotFoundException("Hotel not found with id: " + id);
                });

        hotelMapper.updateEntity(hotelDto, hotel);
        Hotel updatedHotel = hotelRepository.save(hotel);
        return hotelMapper.toDto(updatedHotel);
    }

    @Override
    public void deleteHotel(Long id) {
        log.info("Deleting hotel with id={}", id);
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Hotel not found for deletion with id={}", id);
                    return new ResourceNotFoundException("Hotel not found with id: " + id);
                });
        hotelRepository.delete(hotel);
    }
}
