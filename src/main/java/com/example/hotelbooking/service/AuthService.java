package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.LoginDTO;
import com.example.hotelbooking.dto.UserRequestDTO;
import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.repository.UserRepository;

public interface AuthService {

    UserResponseDTO register(UserRequestDTO dto);

    void login(LoginDTO dto);

    void logout();

    boolean isAuthenticated();
}
