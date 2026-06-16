package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.entity.enums.UserRole;
import org.springframework.data.domain.Page;

public interface UserService {

    Page<UserResponseDTO> getUsers(int page, int size);

    UserResponseDTO getById(String id);

    void changeRole(String userId, UserRole role);

    void deleteUser(String userId);
}
