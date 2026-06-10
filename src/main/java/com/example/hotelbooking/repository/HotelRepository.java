package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface HotelRepository extends MongoRepository<Hotel, String> {

    Page<Hotel> findByCityIgnoreCase(String city, Pageable pageable);

    Page<Hotel> findByCountryIgnoreCase(String country, Pageable pageable);

    Page<Hotel> findByRating(Double rating, Pageable pageable);

    Page<Hotel> findByManagerId(String managerId, Pageable pageable);

    Optional<Hotel> findByNameAndCity(String name, String city);

    boolean existsByNameAndCity(String name, String city);
}
