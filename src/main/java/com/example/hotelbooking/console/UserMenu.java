package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.enums.UserRole;
import com.example.hotelbooking.exception.AccessDeniedException;
import com.example.hotelbooking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class UserMenu {

    private final UserService userService;

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        while (true) {

            try {

                System.out.println("\n===== USER MANAGEMENT =====");
                System.out.println("1. View users");
                System.out.println("2. Change role");
                System.out.println("3. Delete user");
                System.out.println("0. Back");

                int choice =
                        Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> showUsers();

                    case 2 -> changeRole();

                    case 3 -> deleteUser();

                    case 0 -> {
                        return;
                    }

                    default -> System.out.println("Invalid option");
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showUsers() {

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<UserResponseDTO> users = userService.getUsers(page, size);

        users.getContent().forEach(user ->
                System.out.printf(
                        "ID=%s | Username=%s | Email=%s | Role=%s%n",
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole()
                ));

        System.out.println(
                "\nPage "
                        + (users.getNumber() + 1)
                        + " of "
                        + users.getTotalPages()
        );

        System.out.println("Total users: " + users.getTotalElements());
    }

    private void changeRole() {

        System.out.print("User ID: ");
        String userId = scanner.nextLine();

        System.out.println("1. ADMIN");
        System.out.println("2. HOTEL_MANAGER");
        System.out.println("3. CUSTOMER");

        int choice = Integer.parseInt(scanner.nextLine());

        UserRole role = switch (choice) {

            case 1 -> UserRole.ADMIN;

            case 2 -> UserRole.HOTEL_MANAGER;

            case 3 -> UserRole.CUSTOMER;

            default -> throw new AccessDeniedException("Invalid role");
        };

        userService.changeRole(userId, role);

        System.out.println("Role updated successfully.");
    }

    private void deleteUser() {

        System.out.print("User ID: ");
        String userId = scanner.nextLine();

        userService.deleteUser(userId);

        System.out.println("User deleted successfully.");
    }
}