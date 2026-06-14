package com.example.hotelbooking.entity;

import com.example.hotelbooking.enums.AuditAction;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@Document("audit_logs")
public class AuditLog {

    @Id
    private String id;

    private AuditAction action;

    @DBRef
    private User performedBy;

    private LocalDateTime createdAt;

    private String details;
}
