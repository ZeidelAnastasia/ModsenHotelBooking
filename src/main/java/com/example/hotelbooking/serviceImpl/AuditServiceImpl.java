package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.entity.AuditLog;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.AuditAction;
import com.example.hotelbooking.repository.AuditLogRepository;
import com.example.hotelbooking.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public void log(AuditAction action, User user, String details) {

        AuditLog log = AuditLog.builder()
                .action(action)
                .performedBy(user)
                .details(details)
                .createdAt(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }

    @Override
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public List<AuditLog> getLogsByAction(String action) {

        AuditAction auditAction = AuditAction.valueOf(action);

        return auditLogRepository.findByAction(auditAction);
    }

    @Override
    public List<AuditLog> getLogsByUser(String userId) {
        return auditLogRepository.findByPerformedBy(userId);
    }
}
