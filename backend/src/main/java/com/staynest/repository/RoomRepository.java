package com.staynest.repository;

import com.staynest.entity.Room;
import com.staynest.entity.enums.RoomStatus;
import com.staynest.entity.enums.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByHotelId(Long hotelId);
    List<Room> findByHotelIdAndStatus(Long hotelId, RoomStatus status);
    List<Room> findByHotelIdAndStatusAndType(Long hotelId, RoomStatus status, RoomType type);
    boolean existsByHotelIdAndStatusAndType(Long hotelId, RoomStatus status, RoomType type);
}
