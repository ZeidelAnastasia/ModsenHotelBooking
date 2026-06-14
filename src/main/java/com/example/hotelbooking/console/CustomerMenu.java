package com.example.hotelbooking.console;

import com.example.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class CustomerMenu {

    private final AuthService authService;

    private final CustomerRoomMenu customerRoomMenu;
    private final BookingMenu bookingMenu;
    private final CancellationRequestMenu requestMenu;

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        while (true) {

            try {

                System.out.println("\n===== CUSTOMER MENU =====");
                System.out.println("1. Browse Rooms");
                System.out.println("2. My Bookings");
                System.out.println("3. Cancellation Requests");
                System.out.println("0. Logout");

                System.out.print("Choose option: ");

                int choice =
                        Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> customerRoomMenu.start();

                    case 2 -> bookingMenu.customerMenu();

                    case 3 -> requestMenu.customerMenu();

                    case 0 -> {
                        authService.logout();
                        return;
                    }

                    default ->
                            System.out.println("Invalid option");
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
