package com.example.hotelbooking.exception;

public class UserNotFoundException extends HotelBookingException {

  public UserNotFoundException(String userId) {
    super("User " + userId + " not found");
  }
}
