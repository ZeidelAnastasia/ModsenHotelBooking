package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.BookingRequestDTO;
import com.example.hotelbooking.dto.BookingResponseDTO;

import java.util.List;

public interface BookingService {

    BookingResponseDTO createBooking(BookingRequestDTO dto);

    void requestCancellation(String bookingId);

    List<BookingResponseDTO> getMyBookings();

    List<BookingResponseDTO> getManagerBookings();

    void confirmBooking(String bookingId);

    void completeBooking(String bookingId);
}
