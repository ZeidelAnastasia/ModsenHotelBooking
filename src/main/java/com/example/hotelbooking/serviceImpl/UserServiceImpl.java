package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.AuditAction;
import com.example.hotelbooking.entity.enums.UserRole;
import com.example.hotelbooking.exception.AccessDeniedException;
import com.example.hotelbooking.exception.UserNotFoundException;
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

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Only admins can change roles");
        }

        return userRepository.findAll(PageRequest.of(page, size)).map(userMapper::toDto);
    }

    @Override
    public UserResponseDTO getById(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return userMapper.toDto(user);
    }

    @Override
    public void changeRole(String userId, UserRole newRole) {

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Only admins can change roles");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        UserRole oldRole = user.getRole();

        user.setRole(newRole);

        userRepository.save(user);

        auditService.log(
                AuditAction.CHANGE_ROLE,
                user,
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

        User currentUser = userContext.getCurrentUser();

        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Only admins can change roles");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        user.setDeleted(true);

        userRepository.save(user);
    }
}
