package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.CancellationRequest;
import com.example.hotelbooking.entity.enums.CancellationRequestStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CancellationRequestRepository
        extends MongoRepository<CancellationRequest, String> {

    List<CancellationRequest> findByStatus(
            CancellationRequestStatus status
    );

    List<CancellationRequest> findByUserId(
            String userId
    );
}
