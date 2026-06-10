package com.example.hotelbooking.entity;

import com.example.hotelbooking.enums.CancellationRequestStatus;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@Document(collection = "cancellation_requests")
public class CancellationRequest {

    @Id
    private String id;

    private String bookingId;

    private String userId;

    private CancellationRequestStatus status;

    private LocalDateTime createdAt;
}
