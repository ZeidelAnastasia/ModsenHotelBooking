package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.CancellationRequest;

import java.util.List;

public interface CancellationRequestService {

    CancellationRequest createRequest(String bookingId);

    List<CancellationRequest> getPendingRequest();

    void approveRequest(String requestId);

    void rejectRequest(String requestId);
}
