package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BookingRepository
        extends MongoRepository<Booking, String> {

    Page<Booking> findByUserIdAndIsDeletedFalse(
            String userId,
            Pageable pageable
    );

    List<Booking> findByRoomIdAndStatusInAndIsDeletedFalse(
            String roomId,
            List<BookingStatus> statuses
    );
}
