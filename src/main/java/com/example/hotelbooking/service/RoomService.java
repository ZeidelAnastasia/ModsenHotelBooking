package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.RoomRequestDTO;
import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.enums.RoomType;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface RoomService {

    RoomResponseDTO createRoom(RoomRequestDTO dto);

    RoomResponseDTO updateRoom(String roomId, RoomRequestDTO dto);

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
            int page,
            int size
    );

    Page<RoomResponseDTO> searchByAmenity(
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
