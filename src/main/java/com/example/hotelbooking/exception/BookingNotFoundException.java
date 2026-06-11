package com.example.hotelbooking.exception;

public class BookingNotFoundException extends HotelBookingException {
    public BookingNotFoundException(String bookingId) {
        super("Booking " + bookingId + " not found");
    }
}
