package com.example.hotelbooking.entity;

import com.example.hotelbooking.entity.enums.AuditAction;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Builder
@Setter
@Getter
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
