package com.example.hotelbooking.dto;

import com.example.hotelbooking.enums.BookingStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class BookingResponseDTO {

    private String id;

    private String userId;

    private String roomId;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private BigDecimal totalPrice;

    private BookingStatus status;
}
