package com.example.hotelbooking.exception;

public class HotelNotFoundException extends HotelBookingException {
    public HotelNotFoundException(String hotelId) {
        super("Hotel " + hotelId + " not found");
    }
}
