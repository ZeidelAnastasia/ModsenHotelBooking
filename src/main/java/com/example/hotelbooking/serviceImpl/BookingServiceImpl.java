package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.BookingRequestDTO;
import com.example.hotelbooking.dto.BookingResponseDTO;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.enums.BookingStatus;
import com.example.hotelbooking.enums.UserRole;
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

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(()-> new RoomNotFoundException(dto.getRoomId()));

        boolean hasConflict = bookingRepository.findByRoomIdAndStatusIn(
                room.getId(),
                List.of(BookingStatus.CREATED,
                        BookingStatus.CONFIRMED
                )
        ).stream().anyMatch(
                booking ->
                        dto.getCheckInDate().isBefore(booking.getCheckOutDate()) &&
                                dto.getCheckOutDate().isAfter(booking.getCheckInDate())
        );

        if (hasConflict){
            throw new HotelBookingException("Room is not available for selected dates");
        }

        long nights = ChronoUnit.DAYS.between(
                dto.getCheckInDate(),
                dto.getCheckOutDate()
        );

        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        totalPrice = loyaltyService.applyDiscount(currentUser.getId(), totalPrice);

        Booking booking = Booking.builder()
                .userId(currentUser.getId())
                .roomId(room.getId())
                .checkInDate(dto.getCheckInDate())
                .checkOutDate(dto.getCheckOutDate())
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
    public List<BookingResponseDTO> getMyBookings() {

        User currentUser = userContext.getCurrentUser();

        return bookingRepository.findByUserId(currentUser.getId())
                .stream().map(bookingMapper::toDto).toList();
    }

    @Override
    public List<BookingResponseDTO> getManagerBookings() {

        User currentUser = userContext.getCurrentUser();

        List<String> managerHotelIds = hotelRepository.findByManagerId(
                currentUser.getId(),
                Pageable.unpaged()
        ).getContent().stream().map(Hotel::getId).toList();

        List<String> roomIds = roomRepository.findAll()
                .stream()
                .filter(room -> managerHotelIds.contains(room.getHotelId()))
                .map(Room::getId).toList();

        return bookingRepository.findAll()
                .stream()
                .filter(booking -> roomIds.contains(booking.getRoomId()))
                .map(bookingMapper::toDto)
                .toList();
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
