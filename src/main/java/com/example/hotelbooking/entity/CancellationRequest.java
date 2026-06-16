package com.example.hotelbooking.entity;

import com.example.hotelbooking.entity.enums.CancellationRequestStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "cancellation_requests")
public class CancellationRequest {

    @Id
    private String id;

    private String bookingId;

    private String userId;

    private CancellationRequestStatus status;

    private LocalDateTime createdAt;
}
