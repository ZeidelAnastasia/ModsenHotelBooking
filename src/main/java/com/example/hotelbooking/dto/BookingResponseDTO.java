package com.example.hotelbooking.dto;

import com.example.hotelbooking.entity.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponseDTO(
        String id,
        String userId,
        String roomId,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        BigDecimal totalPrice,
        BookingStatus status
) {
}
