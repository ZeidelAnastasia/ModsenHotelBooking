package com.example.hotelbooking.dto;

public record HotelResponseDTO(
        String id,
        String name,
        String city,
        String country,
        String address,
        Double rating,
        String managerId
) {
}
