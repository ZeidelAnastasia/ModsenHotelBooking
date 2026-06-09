package com.example.hotelbooking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "hotels")
@CompoundIndex(
        name = "hotel_city_unique",
        def = "{'name':1,'city':1}",
        unique = true
)
public class Hotel {

    @Id
    private Long id;

    private String name;

    private String city;

    private String country;

    private String address;

    private Double rating;

    private UUID managerId;

    private boolean isDeleted;
}
