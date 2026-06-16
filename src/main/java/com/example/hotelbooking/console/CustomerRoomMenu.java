package com.example.hotelbooking.console;

import com.example.hotelbooking.service.RoomService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class CustomerRoomMenu extends BaseRoomMenu {

    public CustomerRoomMenu(RoomService roomService, Scanner scanner) {
        super(roomService, scanner);
    }

    public void start() {

        while(true) {

            System.out.println("\n===== ROOMS =====");
            System.out.println("1. View Hotel Rooms");
            System.out.println("2. Filter Rooms");
            System.out.println("3. Find Available Rooms");
            System.out.println("0. Back");

            int choice =
                    Integer.parseInt(scanner.nextLine());

            switch (choice) {

                case 1 -> viewHotelRooms();

                case 2 -> filterRooms();

                case 3 -> findAvailableRooms();

                case 0 -> {
                    return;
                }

                default ->
                        System.out.println("Invalid option");
            }
        }
    }
}
