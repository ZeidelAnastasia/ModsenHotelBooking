package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.HotelRequestDTO;
import com.example.hotelbooking.dto.HotelResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public interface HotelService {

    @Transactional
    HotelResponseDTO createHotel(HotelRequestDTO dto);

    @Transactional
    HotelResponseDTO updateHotel(String hotelId, HotelRequestDTO dto);

    @Transactional
    void deleteHotel(String hotelId);

    @Transactional(readOnly = true)
    HotelResponseDTO getHotelById(String hotelId);

    @Transactional(readOnly = true)
    Page<HotelResponseDTO> searchHotels(
            String city,
            String country,
            Double minRating,
            int page,
            int size,
            String sortBy
    );
}
