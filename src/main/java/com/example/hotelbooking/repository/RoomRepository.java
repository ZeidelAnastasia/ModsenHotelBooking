package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface RoomRepository extends MongoRepository<Room, String> {

    Page<Room> findByHotelId(String hotelId, Pageable pageable);

    Page<Room> findByRoomType(RoomType roomType, Pageable pageable);

    Page<Room> findByCapacityGreaterThenEqual(Integer capacity, Pageable pageable);

    Page<Room> findByPricePerNightBetween(
            BigDecimal min,
            BigDecimal max,
            Pageable pageable
    );

    @Query("{ 'amenities' : { $regex: ?0, $options: 'i' } }")
    Page<Room> findByAmenityContaining(String amenity, Pageable pageable);
}
