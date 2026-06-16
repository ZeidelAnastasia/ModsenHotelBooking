package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.RoomRequestDTO;
import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.entity.enums.RoomType;
import com.example.hotelbooking.exception.HotelBookingException;
import com.example.hotelbooking.service.RoomService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

@Component
public class ManagerRoomMenu extends BaseRoomMenu {

    public ManagerRoomMenu(RoomService roomService, Scanner scanner) {

        super(roomService, scanner);
    }

    public void start() {

        while (true) {

            System.out.println("\n===== ROOM MANAGEMENT =====");
            System.out.println("1. Create Room");
            System.out.println("2. Update Room");
            System.out.println("3. Delete Room");
            System.out.println("4. View Hotel Rooms");
            System.out.println("5. Filter Rooms");
            System.out.println("6. Find Available Rooms");
            System.out.println("0. Back");

            int choice =
                    Integer.parseInt(scanner.nextLine());

            switch (choice) {

                case 1 -> createRoom();

                case 2 -> updateRoom();

                case 3 -> deleteRoom();

                case 4 -> viewHotelRooms();

                case 5 -> filterRooms();

                case 6 -> findAvailableRooms();

                case 0 -> {
                    return;
                }

                default -> System.out.println("Invalid option");
            }
        }
    }

    private void createRoom() {

        System.out.print("Hotel ID: ");
        String hotelId = scanner.nextLine();

        System.out.print("Price per night: ");
        BigDecimal pricePerNight = new BigDecimal(scanner.nextLine());

        System.out.print("Capacity: ");
        Integer capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Amenities (comma separated): ");
        List<String> amenities =
                Arrays.stream(scanner.nextLine().split(","))
                        .map(String::trim)
                        .toList();

        System.out.print("Area: ");
        Double area = Double.parseDouble(scanner.nextLine());

        RoomRequestDTO dto = new RoomRequestDTO(
                hotelId,
                readRoomType(),
                pricePerNight,
                capacity,
                description,
                amenities,
                area
        );

        RoomResponseDTO room = roomService.createRoom(dto);

        System.out.println("Room created. ID = " + room.id());
    }

    private void updateRoom() {

        System.out.print("Room ID: ");
        String roomId = scanner.nextLine();

        System.out.print("Hotel ID: ");
        String hotelId = scanner.nextLine();

        System.out.print("Price per night: ");
        BigDecimal pricePerNight = new BigDecimal(scanner.nextLine());

        System.out.print("Capacity: ");
        Integer capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Amenities (comma separated): ");
        List<String> amenities =
                Arrays.stream(scanner.nextLine().split(","))
                        .map(String::trim)
                        .toList();

        System.out.print("Area: ");
        Double area = Double.parseDouble(scanner.nextLine());

        RoomRequestDTO dto = new RoomRequestDTO(
                hotelId,
                readRoomType(),
                pricePerNight,
                capacity,
                description,
                amenities,
                area
        );

        roomService.updateRoom(roomId, dto);

        System.out.println("Room updated successfully.");
    }

    private void deleteRoom() {

        System.out.print("Room ID: ");
        String roomId = scanner.nextLine();

        roomService.deleteRoom(roomId);

        System.out.println("Room deleted successfully.");
    }

    private RoomType readRoomType() {

        System.out.println("1. SINGLE");
        System.out.println("2. DOUBLE");
        System.out.println("3. SUITE");
        System.out.println("4. DELUXE");

        int choice = Integer.parseInt(scanner.nextLine());

        return switch (choice) {

            case 1 -> RoomType.SINGLE;

            case 2 -> RoomType.DOUBLE;

            case 3 -> RoomType.SUITE;

            case 4 -> RoomType.DELUXE;

            default -> throw new HotelBookingException("Invalid room type");
        };
    }
}
