package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.BookingRequestDTO;
import com.example.hotelbooking.dto.BookingResponseDTO;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.BookingStatus;
import com.example.hotelbooking.entity.enums.UserRole;
import com.example.hotelbooking.exception.*;
import com.example.hotelbooking.mapper.BookingMapper;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.security.UserContext;
import com.example.hotelbooking.service.BookingService;
import com.example.hotelbooking.service.CancellationRequestService;
import com.example.hotelbooking.service.LoyaltyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final BookingMapper bookingMapper;
    private final UserContext userContext;
    private final LoyaltyService loyaltyService;
    private final CancellationRequestService requestService;

    @Override
    public BookingResponseDTO createBooking(BookingRequestDTO dto) {

        User currentUser = userContext.getCurrentUser();

        if (userContext.getCurrentUser().getRole() != UserRole.CUSTOMER) {

            throw new AccessDeniedException("Only customers can create bookings");
        }

        Room room = roomRepository.findById(dto.roomId())
                .orElseThrow(()-> new RoomNotFoundException(dto.roomId()));

        boolean hasConflict = bookingRepository.findByRoomIdAndStatusInAndIsDeletedFalse(
                room.getId(),
                List.of(BookingStatus.CREATED,
                        BookingStatus.CONFIRMED
                )
        ).stream().anyMatch(
                booking ->
                        dto.checkInDate().isBefore(booking.getCheckOutDate()) &&
                                dto.checkOutDate().isAfter(booking.getCheckInDate())
        );

        if (hasConflict){
            throw new HotelBookingException("Room is not available for selected dates");
        }

        long nights = ChronoUnit.DAYS.between(
                dto.checkInDate(),
                dto.checkOutDate()
        );

        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        totalPrice = loyaltyService.applyDiscount(currentUser.getId(), totalPrice);

        Booking booking = Booking.builder()
                .userId(currentUser.getId())
                .roomId(room.getId())
                .checkInDate(dto.checkInDate())
                .checkOutDate(dto.checkOutDate())
                .totalPrice(totalPrice)
                .status(BookingStatus.CREATED)
                .isDeleted(false)
                .build();
        Booking savedBooking = bookingRepository.save(booking);

        return bookingMapper.toDto(savedBooking);
    }

    @Override
    public void requestCancellation(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        User currentUser =
                userContext.getCurrentUser();

        if (!booking.getUserId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can cancel only your bookings");
        }

        requestService.createRequest(bookingId);
    }

    @Override
    public Page<BookingResponseDTO> getMyBookings(
            int page,
            int size
    ) {

        User currentUser = userContext.getCurrentUser();

        Pageable pageable = PageRequest.of(page, size);

        return bookingRepository.findByUserIdAndIsDeletedFalse(
                currentUser.getId(),
                pageable
        ).map(bookingMapper::toDto);
    }

    @Override
    public Page<BookingResponseDTO> getManagerBookings(
            int page,
            int size
    ) {

        User currentUser = userContext.getCurrentUser();

        List<String> managerHotelIds =
                hotelRepository.findByManagerIdAndIsDeletedFalse(
                                currentUser.getId(),
                                Pageable.unpaged()
                        )
                        .getContent()
                        .stream()
                        .map(Hotel::getId)
                        .toList();

        List<String> roomIds =
                roomRepository.findAll()
                        .stream()
                        .filter(room ->
                                managerHotelIds.contains(
                                        room.getHotelId()
                                )
                        )
                        .map(Room::getId)
                        .toList();

        List<BookingResponseDTO> bookings =
                bookingRepository.findAll()
                        .stream()
                        .filter(booking ->
                                roomIds.contains(
                                        booking.getRoomId()
                                )
                        )
                        .map(bookingMapper::toDto)
                        .toList();

        Pageable pageable = PageRequest.of(page, size);

        int start = (int) pageable.getOffset();

        int end = Math.min(
                start + pageable.getPageSize(),
                bookings.size()
        );

        List<BookingResponseDTO> pageContent = start >= bookings.size()
                ? List.of()
                : bookings.subList(start, end);

        return new PageImpl<>(
                pageContent,
                pageable,
                bookings.size()
        );
    }

    @Override
    public void confirmBooking(String bookingId) {

        if (userContext.getCurrentUser().getRole() != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Only managers can confirm bookings");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        Room room = roomRepository.findById(booking.getRoomId())
                .orElseThrow(()-> new RoomNotFoundException(booking.getRoomId()));

        Hotel hotel = hotelRepository.findById(room.getHotelId())
                .orElseThrow(() -> new HotelNotFoundException(room.getHotelId()));

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        booking.setStatus(BookingStatus.CONFIRMED);

        bookingRepository.save(booking);
    }

    @Override
    public void completeBooking(String bookingId) {

        if (userContext.getCurrentUser().getRole() != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Only managers can complete bookings");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        Room room = roomRepository.findById(booking.getRoomId())
                .orElseThrow(()-> new RoomNotFoundException(booking.getRoomId()));

        Hotel hotel = hotelRepository.findById(room.getHotelId())
                .orElseThrow(() -> new HotelNotFoundException(room.getHotelId()));

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        booking.setStatus(BookingStatus.COMPLETED);

        bookingRepository.save(booking);

        loyaltyService.addPoints(booking.getUserId(),
                booking.getTotalPrice()
        );
    }
}
