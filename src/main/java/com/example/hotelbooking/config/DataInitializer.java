package com.example.hotelbooking.config;

import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.UserRole;
import com.example.hotelbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {

        if(!userRepository.existsByUsername("admin")) {

            User admin = User.builder()
                    .username("admin")
                    .email("admin@gmail.com")
                    .passwordHash(encoder.encode("admin"))
                    .role(UserRole.ADMIN)
                    .isDeleted(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            userRepository.save(admin);
        }

        if(!userRepository.existsByUsername("manager")) {

            User manager = User.builder()
                    .username("manager")
                    .email("manager@gmail.com")
                    .passwordHash(encoder.encode("manager"))
                    .role(UserRole.HOTEL_MANAGER)
                    .isDeleted(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            userRepository.save(manager);
        }
    }
}
