package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.RoomRequestDTO;
import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.enums.RoomType;
import com.example.hotelbooking.enums.UserRole;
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

        Hotel hotel = hotelRepository.findById(dto.getHotelId())
                .orElseThrow(() -> new HotelNotFoundException(dto.getHotelId()));

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        Room room = Room.builder()
                .hotelId(dto.getHotelId())
                .roomType(dto.getRoomType())
                .pricePerNight(dto.getPricePerNight())
                .capacity(dto.getCapacity())
                .description(dto.getDescription())
                .amenities(dto.getAmenities())
                .area(dto.getArea())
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

        Hotel hotel = hotelRepository.findById(dto.getHotelId())
                .orElseThrow(() -> new HotelNotFoundException(dto.getHotelId()));

        User currentUser =
                userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(()-> new RoomNotFoundException(roomId));

        room.setHotelId(dto.getHotelId());
        room.setRoomType(dto.getRoomType());
        room.setPricePerNight(dto.getPricePerNight());
        room.setCapacity(dto.getCapacity());
        room.setDescription(dto.getDescription());
        room.setAmenities(dto.getAmenities());
        room.setArea(dto.getArea());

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
    public Page<RoomResponseDTO> filterRooms(RoomType roomType, Integer capacity, BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {

        Query query = new Query();

        query.addCriteria(Criteria.where("isDeleted").is(false)
        );

        if (roomType != null) {
            query.addCriteria(Criteria.where("roomType").is(roomType)
            );
        }

        if (capacity != null) {
            query.addCriteria(
                    Criteria.where("capacity").gte(capacity)
            );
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

        long total = mongoTemplate.count(query, Room.class);

        Pageable pageable = PageRequest.of(page, size);

        query.with(pageable);

        List<RoomResponseDTO> rooms = mongoTemplate.find(query, Room.class)
                .stream().map(roomMapper::toDto).toList();

        return new PageImpl<>(rooms, pageable, total);
    }

    @Override
    public Page<RoomResponseDTO> searchByAmenity(
            String amenity,
            int page,
            int size
    ) {

        Query query = new Query();

        query.addCriteria(
                Criteria.where("isDeleted").is(false)
        );

        query.addCriteria(
                Criteria.where("amenities").regex(amenity, "i")
        );

        long total =
                mongoTemplate.count(
                        query,
                        Room.class
                );

        Pageable pageable =
                PageRequest.of(page, size);

        query.with(pageable);

        List<RoomResponseDTO> rooms =
                mongoTemplate.find(
                                query,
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

    @Override
    public Page<RoomResponseDTO> findAvailableRooms(
            LocalDate checkIn,
            LocalDate checkOut,
            int page,
            int size
    ) {

        List<Room> availableRooms =
                roomRepository.findByIsDeletedFalse()
                        .stream()
                        .filter(room ->
                                isRoomAvailable(
                                        room.getId(),
                                        checkIn,
                                        checkOut
                                ))
                        .toList();

        Pageable pageable =
                PageRequest.of(page, size);

        int start =
                (int) pageable.getOffset();

        int end =
                Math.min(
                        start + pageable.getPageSize(),
                        availableRooms.size()
                );

        List<RoomResponseDTO> content =
                availableRooms.subList(start, end)
                        .stream()
                        .map(roomMapper::toDto)
                        .toList();

        return new PageImpl<>(
                content,
                pageable,
                availableRooms.size()
        );
    }

    private boolean isRoomAvailable(
            String roomId,
            LocalDate checkIn,
            LocalDate checkOut
    ) {

        List<Booking> bookings =
                bookingRepository.findByRoomIdAndStatusIn(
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
