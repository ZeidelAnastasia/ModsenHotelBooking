package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.enums.BookingStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BookingRepository
        extends MongoRepository<Booking, String> {

    List<Booking> findByUserId(String userId);

    List<Booking> findByRoomId(String roomId);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByRoomIdAndStatusIn(
            String roomId,
            List<BookingStatus> statuses
    );
}
