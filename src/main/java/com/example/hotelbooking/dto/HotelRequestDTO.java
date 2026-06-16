package com.example.hotelbooking.dto;

import jakarta.validation.constraints.NotBlank;

public record HotelRequestDTO(

        @NotBlank(message = "Name cannot be empty")
        String name,

        @NotBlank(message = "City cannot be empty")
        String city,

        @NotBlank(message = "Country cannot be empty")
        String country,

        @NotBlank(message = "Address cannot be empty")
        String address,

        String managerId
) {
}
