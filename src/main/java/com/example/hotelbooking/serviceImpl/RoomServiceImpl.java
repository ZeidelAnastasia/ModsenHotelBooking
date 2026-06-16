package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.RoomRequestDTO;
import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.BookingStatus;
import com.example.hotelbooking.entity.enums.RoomType;
import com.example.hotelbooking.entity.enums.UserRole;
import com.example.hotelbooking.exception.AccessDeniedException;
import com.example.hotelbooking.exception.HotelNotFoundException;
import com.example.hotelbooking.exception.RoomNotFoundException;
import com.example.hotelbooking.mapper.RoomMapper;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.security.UserContext;
import com.example.hotelbooking.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;
    private final RoomMapper roomMapper;
    private final MongoTemplate mongoTemplate;
    private final UserContext userContext;

    @Override
    public RoomResponseDTO createRoom(RoomRequestDTO dto) {

        UserRole role = userContext.getCurrentUser().getRole();

        if (role != UserRole.ADMIN && role != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Access denied");
        }

        Hotel hotel = hotelRepository.findById(dto.hotelId())
                .orElseThrow(() -> new HotelNotFoundException(dto.hotelId()));

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        Room room = Room.builder()
                .hotelId(dto.hotelId())
                .roomType(dto.roomType())
                .pricePerNight(dto.pricePerNight())
                .capacity(dto.capacity())
                .description(dto.description())
                .amenities(dto.amenities())
                .area(dto.area())
                .build();

        Room savedRoom = roomRepository.save(room);

        return roomMapper.toDto(savedRoom);
    }

    @Override
    public RoomResponseDTO updateRoom(String roomId, RoomRequestDTO dto) {

        UserRole role = userContext.getCurrentUser().getRole();

        if (role != UserRole.ADMIN && role != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Access denied");
        }

        Hotel hotel = hotelRepository.findById(dto.hotelId())
                .orElseThrow(() -> new HotelNotFoundException(dto.hotelId()));

        User currentUser =
                userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(()-> new RoomNotFoundException(roomId));

        room.setRoomType(dto.roomType());
        room.setPricePerNight(dto.pricePerNight());
        room.setCapacity(dto.capacity());
        room.setDescription(dto.description());
        room.setAmenities(dto.amenities());
        room.setArea(dto.area());

        Room updatedRoom = roomRepository.save(room);

        return roomMapper.toDto(updatedRoom);
    }

    @Override
    public void deleteRoom(String roomId) {

        UserRole role = userContext.getCurrentUser().getRole();

        if (role != UserRole.ADMIN && role != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Access denied");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(()-> new RoomNotFoundException(roomId));

        Hotel hotel = hotelRepository.findById(room.getHotelId())
                .orElseThrow(() -> new HotelNotFoundException(room.getHotelId()));

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        room.setDeleted(true);

        roomRepository.save(room);
    }

    @Override
    public RoomResponseDTO getRoomById(String roomId) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(()-> new RoomNotFoundException(roomId));

        return roomMapper.toDto(room);
    }

    @Override
    public Page<RoomResponseDTO> getHotelRooms(String hotelId, int page, int size) {

        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));


        Pageable pageable = PageRequest.of(page, size);

        return roomRepository
                .findByHotelIdAndIsDeletedFalse(
                        hotelId,
                        pageable
                )
                .map(roomMapper::toDto);
    }

    @Override
    public Page<RoomResponseDTO> filterRooms(
            RoomType roomType,
            Integer capacity,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String amenity,
            int page,
            int size
    ) {

        Query query = new Query();

        query.addCriteria(Criteria.where("isDeleted").is(false));

        if (roomType != null) {
            query.addCriteria(Criteria.where("roomType").is(roomType));
        }

        if (capacity != null) {
            query.addCriteria(Criteria.where("capacity").gte(capacity));
        }

        if (minPrice != null || maxPrice != null) {

            Criteria priceCriteria = Criteria.where("pricePerNight");

            if (minPrice != null) {
                priceCriteria.gte(minPrice);
            }

            if (maxPrice != null) {
                priceCriteria.lte(maxPrice);
            }

            query.addCriteria(priceCriteria);
        }

        if (amenity != null && !amenity.isBlank()) {

            query.addCriteria(
                    Criteria.where("amenities").regex(amenity, "i")
            );
        }

        long total = mongoTemplate.count(query, Room.class);

        Pageable pageable = PageRequest.of(page, size);

        query.with(pageable);

        List<RoomResponseDTO> rooms = mongoTemplate
                .find(query, Room.class)
                .stream()
                .map(roomMapper::toDto)
                .toList();

        return new PageImpl<>(rooms, pageable, total);
    }

    @Override
    public Page<RoomResponseDTO> findAvailableRooms(
            LocalDate checkIn,
            LocalDate checkOut,
            int page,
            int size
    ) {

        Query bookingQuery = new Query();

        bookingQuery.addCriteria(
                Criteria.where("status")
                        .in(
                                BookingStatus.CREATED,
                                BookingStatus.CONFIRMED
                        )
        );

        bookingQuery.addCriteria(Criteria.where("checkInDate").lt(checkOut));

        bookingQuery.addCriteria(Criteria.where("checkOutDate").gt(checkIn));

        List<String> occupiedRoomIds =
                mongoTemplate.find(
                                bookingQuery,
                                Booking.class
                        )
                        .stream()
                        .map(Booking::getRoomId)
                        .distinct()
                        .toList();

        Query roomQuery = new Query();

        roomQuery.addCriteria(Criteria.where("isDeleted").is(false));

        if (!occupiedRoomIds.isEmpty()) {

            roomQuery.addCriteria(Criteria.where("id").nin(occupiedRoomIds));
        }

        long total = mongoTemplate.count(
                roomQuery,
                Room.class
        );

        Pageable pageable = PageRequest.of(page, size);

        roomQuery.with(pageable);

        List<RoomResponseDTO> rooms =
                mongoTemplate.find(
                                roomQuery,
                                Room.class
                        )
                        .stream()
                        .map(roomMapper::toDto)
                        .toList();

        return new PageImpl<>(
                rooms,
                pageable,
                total
        );
    }

    private boolean isRoomAvailable(
            String roomId,
            LocalDate checkIn,
            LocalDate checkOut
    ) {

        List<Booking> bookings =
                bookingRepository.findByRoomIdAndStatusInAndIsDeletedFalse(
                        roomId,
                        List.of(
                                BookingStatus.CREATED,
                                BookingStatus.CONFIRMED
                        )
                );

        return bookings.stream()
                .noneMatch(booking ->
                        checkIn.isBefore(booking.getCheckOutDate()) &&
                                checkOut.isAfter(booking.getCheckInDate())
                );
    }
}
