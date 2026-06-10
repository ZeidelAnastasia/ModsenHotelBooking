package com.example.hotelbooking.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingRequestDTO {

    private String roomId;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;
}
