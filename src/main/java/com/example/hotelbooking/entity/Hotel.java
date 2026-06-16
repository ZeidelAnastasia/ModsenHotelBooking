package com.example.hotelbooking.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Builder
@Setter
@Getter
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
    private String id;

    private String name;

    private String city;

    private String country;

    private String address;

    private Double rating;

    private String managerId;

    private boolean isDeleted;
}
