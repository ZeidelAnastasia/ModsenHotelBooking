package com.example.hotelbooking.dto;

import com.example.hotelbooking.enums.RoomType;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RoomResponseDTO {

    private String id;

    private String hotelId;

    private RoomType roomType;

    private BigDecimal pricePerNight;

    private Integer capacity;

    private String description;

    private List<String> amenities;

    private Double area;
}
