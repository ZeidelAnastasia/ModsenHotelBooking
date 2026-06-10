package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface RoomRepository
        extends MongoRepository<Room, String> {

    Page<Room> findByHotelIdAndIsDeletedFalse(
            String hotelId,
            Pageable pageable
    );

    List<Room> findByIsDeletedFalse();
}
