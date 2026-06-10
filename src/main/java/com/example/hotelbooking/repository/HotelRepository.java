package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface HotelRepository extends MongoRepository<Hotel, String> {

    Page<Hotel> findByCityIgnoreCase(String city, Pageable pageable);

    Page<Hotel> findByCountryIgnoreCase(String country, Pageable pageable);

    Page<Hotel> findByRatingGreaterThanEqual(Double rating, Pageable pageable);

    Page<Hotel> findByManagerId(String managerId, Pageable pageable);

    Optional<Hotel> findByNameAndCity(String name, String city);

    @Query("""
{
    'isDeleted': false,
    'city': { $regex: ?0, $options: 'i' },
    'country': { $regex: ?1, $options: 'i' },
    'rating': { $gte: ?2 }
}
""")
    Page<Hotel> searchHotels(
            String city,
            String country,
            Double rating,
            Pageable pageable
    );

    boolean existsByNameAndCity(String name, String city);
}
