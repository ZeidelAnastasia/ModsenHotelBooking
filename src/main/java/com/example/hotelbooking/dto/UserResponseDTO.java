package com.example.hotelbooking.dto;

import com.example.hotelbooking.entity.enums.UserRole;

import java.time.LocalDateTime;

public record UserResponseDTO(
        String id,
        String username,
        String email,
        UserRole role,
        boolean deleted,
        LocalDateTime createdAt
) {
}
