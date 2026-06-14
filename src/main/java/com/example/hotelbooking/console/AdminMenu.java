package com.example.hotelbooking.console;

import com.example.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class AdminMenu {

    private final AuthService authService;

    private final UserMenu userMenu;
    private final HotelMenu hotelMenu;
    private final ManagerRoomMenu managerRoomMenu;

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        while (true) {

            try {

                System.out.println("\n===== ADMIN MENU =====");
                System.out.println("1. User Management");
                System.out.println("2. Hotel Management");
                System.out.println("3. Room Management");
                System.out.println("0. Logout");

                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> userMenu.start();

                    case 2 -> hotelMenu.start();

                    case 3 -> managerRoomMenu.start();

                    case 0 -> {
                        authService.logout();
                        return;
                    }

                    default -> System.out.println("Invalid option");
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}