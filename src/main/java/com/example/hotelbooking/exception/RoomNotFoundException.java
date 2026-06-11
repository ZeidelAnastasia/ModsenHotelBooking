package com.example.hotelbooking.exception;

public class RoomNotFoundException extends HotelBookingException {
    public RoomNotFoundException(String roomId) {
        super("Room " + roomId + " not found");
    }
}
