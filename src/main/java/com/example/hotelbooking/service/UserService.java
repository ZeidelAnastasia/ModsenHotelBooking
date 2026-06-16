package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.entity.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public interface UserService {

    Page<UserResponseDTO> getUsers(int page, int size);

    @Transactional(readOnly = true)
    UserResponseDTO getById(String id);

    @Transactional
    void changeRole(String userId, UserRole role);

    @Transactional
    void deleteUser(String userId);
}
