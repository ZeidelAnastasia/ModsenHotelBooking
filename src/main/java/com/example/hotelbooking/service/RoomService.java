package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.RoomRequestDTO;
import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.entity.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface RoomService {

    @Transactional
    RoomResponseDTO createRoom(RoomRequestDTO dto);

    @Transactional
    RoomResponseDTO updateRoom(String roomId, RoomRequestDTO dto);

    @Transactional
    void deleteRoom(String roomId);

    RoomResponseDTO getRoomById(String roomId);

    Page<RoomResponseDTO> getHotelRooms(
            String hotelId,
            int page,
            int size
    );

    Page<RoomResponseDTO> filterRooms(
            RoomType roomType,
            Integer capacity,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String amenity,
            int page,
            int size
    );

    Page<RoomResponseDTO> findAvailableRooms(
            LocalDate checkIn,
            LocalDate checkOut,
            int page,
            int size
    );
}
