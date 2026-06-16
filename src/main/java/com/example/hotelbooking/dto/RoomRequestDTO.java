package com.example.hotelbooking.dto;

import com.example.hotelbooking.entity.enums.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record RoomRequestDTO (

    String hotelId,

    @NotNull(message = "Room type cannot be empty")
    RoomType roomType,

    @NotNull(message = "Price per night cannot be empty")
    BigDecimal pricePerNight,

    @NotNull(message = "Capacity cannot be empty")
    @Min(value = 1, message = "Capacity can not be less than one")
    Integer capacity,

    String description,

    List<String> amenities,

    @NotNull(message = "Area cannot be empty")
    @Positive(message = "Area can not be negative")
    Double area
){
}
