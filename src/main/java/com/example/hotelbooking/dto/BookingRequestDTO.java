package com.example.hotelbooking.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequestDTO(

        @NotBlank(message = "Room ID cannot be empty")
        String roomId,

        @NotNull(message = "Check-in date cannot be empty")
        @FutureOrPresent
        LocalDate checkInDate,

        @NotNull(message = "Check-out date cannot be empty")
        @FutureOrPresent
        LocalDate checkOutDate
) {
}
