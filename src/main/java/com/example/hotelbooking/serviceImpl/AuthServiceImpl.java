package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.LoginDTO;
import com.example.hotelbooking.dto.UserRequestDTO;
import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.UserRole;
import com.example.hotelbooking.exception.AuthenticationException;
import com.example.hotelbooking.mapper.UserMapper;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.UserContext;
import com.example.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserContext userContext;

    public UserResponseDTO register(UserRequestDTO dto){
        if (userRepository.existsByUsername(dto.username())) {
            throw new AuthenticationException(
                    "User with username " + dto.username() + " already exists"
            );
        }

        if (userRepository.existsByEmail(dto.email())) {
            throw new AuthenticationException(
                    "User with email " + dto.email() + " already exists"
            );
        }

        User user = User.builder()
                .username(dto.username())
                .email(dto.email())
                .passwordHash(passwordEncoder.encode(dto.password()))
                .role(UserRole.CUSTOMER)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        return userMapper.toDto(savedUser);
    }

    @Override
    public void login(LoginDTO dto) {
        User user = userRepository.findByUsernameAndIsDeletedFalse(dto.username())
                .orElseThrow(() -> new AuthenticationException("Invalid username"
                ));
        if (user.isDeleted()) {
            throw new AuthenticationException("User account is deleted");
        }

        boolean passwordMatches = passwordEncoder.matches(
                dto.password(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new AuthenticationException("Invalid password");
        }

        userContext.setCurrentUser(user);
    }

    @Override
    public void logout() {

        userContext.clear();
    }

    @Override
    public boolean isAuthenticated() {

        return userContext.isAuthenticated();
    }
}
