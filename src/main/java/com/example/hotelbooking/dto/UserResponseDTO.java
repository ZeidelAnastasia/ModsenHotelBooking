package com.example.hotelbooking.dto;

import com.example.hotelbooking.enums.UserRole;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UserResponseDTO {

    private String id;

    private String username;

    private String email;

    private UserRole role;

    private boolean deleted;

    private LocalDateTime createdAt;
}
