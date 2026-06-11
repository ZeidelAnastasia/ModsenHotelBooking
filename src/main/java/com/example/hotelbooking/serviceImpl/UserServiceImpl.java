package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.enums.AuditAction;
import com.example.hotelbooking.enums.UserRole;
import com.example.hotelbooking.mapper.UserMapper;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.UserContext;
import com.example.hotelbooking.service.AuditService;
import com.example.hotelbooking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditService auditService;
    private final UserContext userContext;

    @Override
    public Page<UserResponseDTO> getUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size)).map(userMapper::toDto);
    }

    @Override
    public UserResponseDTO getById(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with id " + id + " not found"));

        return userMapper.toDto(user);
    }

    @Override
    public void changeRole(String userId, UserRole newRole) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User with id " + userId + " not found"));

        UserRole oldRole = user.getRole();

        user.setRole(newRole);

        userRepository.save(user);

        auditService.log(
                AuditAction.CHANGE_ROLE,
                user.getId(),
                String.format(
                        "User %s role changed from %s to %s",
                        userContext.getCurrentUser().getUsername(),
                        oldRole,
                        newRole
                )
        );
    }

    @Override
    public void deleteUser(String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User with id " + userId + " not found"));

        user.setDeleted(true);

        userRepository.save(user);
    }
}
