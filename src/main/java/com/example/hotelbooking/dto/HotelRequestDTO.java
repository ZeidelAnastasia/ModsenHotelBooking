package com.example.hotelbooking.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class HotelRequestDTO {

    private String name;

    private String city;

    private String country;

    private String address;

    private String managerId;
}
