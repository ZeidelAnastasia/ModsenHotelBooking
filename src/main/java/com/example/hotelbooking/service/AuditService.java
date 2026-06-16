package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.AuditLog;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.AuditAction;

import java.util.List;

public interface AuditService {

    void log(
            AuditAction action,
            User user,
            String details
    );

    List<AuditLog> getAllLogs();

    List<AuditLog> getLogsByAction(String action);

    List<AuditLog> getLogsByUser(String userId);
}
