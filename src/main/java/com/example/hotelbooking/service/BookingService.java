package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.BookingRequestDTO;
import com.example.hotelbooking.dto.BookingResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface BookingService {

    BookingResponseDTO createBooking(BookingRequestDTO dto);

    void requestCancellation(String bookingId);

    Page<BookingResponseDTO> getMyBookings(
            int page,
            int size
    );

    Page<BookingResponseDTO> getManagerBookings(
            int page,
            int size
    );

    void confirmBooking(String bookingId);

    void completeBooking(String bookingId);
}
