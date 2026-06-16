package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.BookingRequestDTO;
import com.example.hotelbooking.dto.BookingResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BookingService {

    @Transactional
    BookingResponseDTO createBooking(BookingRequestDTO dto);

    @Transactional
    void requestCancellation(String bookingId);

    @Transactional(readOnly = true)
    Page<BookingResponseDTO> getMyBookings(
            int page,
            int size
    );

    @Transactional(readOnly = true)
    Page<BookingResponseDTO> getManagerBookings(
            int page,
            int size
    );

    @Transactional
    void confirmBooking(String bookingId);

    @Transactional
    void completeBooking(String bookingId);
}
