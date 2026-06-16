package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.AuditLog;
import com.example.hotelbooking.entity.enums.AuditAction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    List<AuditLog> findByPerformedBy(String performedBy);

    List<AuditLog> findByAction(AuditAction action);
}
