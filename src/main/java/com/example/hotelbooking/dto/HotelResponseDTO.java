package com.example.hotelbooking.dto;

import lombok.Data;

@Data
public class HotelResponseDTO {

    private String id;

    private String name;

    private String city;

    private String country;

    private String address;

    private Double rating;

    private String managerId;
}
