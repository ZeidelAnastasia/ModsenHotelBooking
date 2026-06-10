package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.HotelRequestDTO;
import com.example.hotelbooking.dto.HotelResponseDTO;
import org.springframework.data.domain.Page;

public interface HotelService {

    HotelResponseDTO createHotel(HotelRequestDTO dto);

    HotelResponseDTO updateHotel(String hotelId, HotelRequestDTO dto);

    void deleteHotel(String hotelId);

    HotelResponseDTO getHotelById(String hotelId);

    Page<HotelResponseDTO> searchHotels(
            String city,
            String country,
            Double minRating,
            int page,
            int size,
            String sortBy
    );
}
