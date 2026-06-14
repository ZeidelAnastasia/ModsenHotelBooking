package com.example.hotelbooking.console;

import com.example.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class ManagerMenu {

    private final AuthService authService;

    private final HotelMenu hotelMenu;
    private final ManagerRoomMenu managerRoomMenu;
    private final BookingMenu bookingMenu;
    private final CancellationRequestMenu cancellationRequestMenu;

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        while (true) {

            try {

                System.out.println("\n===== HOTEL MANAGER MENU =====");
                System.out.println("1. Manage Hotels");
                System.out.println("2. Manage Rooms");
                System.out.println("3. View Bookings");
                System.out.println("4. Cancellation Requests");
                System.out.println("0. Logout");

                System.out.print("Choose option: ");

                int choice =
                        Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> hotelMenu.start();

                    case 2 -> managerRoomMenu.start();

                    case 3 -> bookingMenu.managerMenu();

                    case 4 -> cancellationRequestMenu.managerMenu();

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
