package com.example.hotelbooking.entity;

import com.example.hotelbooking.enums.RoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rooms")
public class Room {

    @Id
    private String id;

    private String hotelId;

    private RoomType roomType;

    private BigDecimal pricePerNight;

    private Integer capacity;

    private String description;

    private List<String> amenities;

    private Double area;

    private boolean isDeleted;
}
