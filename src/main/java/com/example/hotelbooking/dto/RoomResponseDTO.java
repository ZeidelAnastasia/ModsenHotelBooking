package com.example.hotelbooking.dto;

import com.example.hotelbooking.entity.enums.RoomType;

import java.math.BigDecimal;
import java.util.List;

public record RoomResponseDTO(
        String id,
        String hotelId,
        RoomType roomType,
        BigDecimal pricePerNight,
        Integer capacity,
        String description,
        List<String> amenities,
        Double area
) {
}
