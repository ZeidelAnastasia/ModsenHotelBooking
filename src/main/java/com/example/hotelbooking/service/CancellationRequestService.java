package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.CancellationRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CancellationRequestService {

    CancellationRequest createRequest(String bookingId);

    @Transactional(readOnly = true)
    List<CancellationRequest> getPendingRequest();

    @Transactional
    void approveRequest(String requestId);

    @Transactional
    void rejectRequest(String requestId);
}
