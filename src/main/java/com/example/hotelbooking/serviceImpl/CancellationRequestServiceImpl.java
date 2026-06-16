package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.CancellationRequest;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.BookingStatus;
import com.example.hotelbooking.entity.enums.CancellationRequestStatus;
import com.example.hotelbooking.exception.BookingNotFoundException;
import com.example.hotelbooking.exception.HotelBookingException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.CancellationRequestRepository;
import com.example.hotelbooking.security.UserContext;
import com.example.hotelbooking.service.CancellationRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CancellationRequestServiceImpl implements CancellationRequestService {

    private final CancellationRequestRepository requestRepository;
    private final BookingRepository bookingRepository;
    private final UserContext userContext;

    @Override
    public CancellationRequest createRequest(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        User currentUser = userContext.getCurrentUser();

        CancellationRequest request = CancellationRequest.builder()
                .bookingId(bookingId)
                .userId(currentUser.getId())
                .status(CancellationRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        return requestRepository.save(request);
    }

    @Override
    public List<CancellationRequest> getPendingRequest() {

        return requestRepository.findByStatus(
                CancellationRequestStatus.PENDING
        );
    }

    @Override
    public void approveRequest(String requestId) {

        CancellationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new HotelBookingException("Request not found"));

        request.setStatus(CancellationRequestStatus.APPROVED);

        requestRepository.save(request);

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new BookingNotFoundException(request.getBookingId()));

        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepository.save(booking);
    }

    @Override
    public void rejectRequest(String requestId) {

        CancellationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new HotelBookingException("Request not found"));

        request.setStatus(CancellationRequestStatus.REJECTED);

        requestRepository.save(request);
    }
}
