package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.RoomRequestDTO;
import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.enums.RoomType;
import com.example.hotelbooking.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class RoomMenu {

    private final RoomService roomService;

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        while (true) {

            try {

                System.out.println("\n===== ROOM MANAGEMENT =====");
                System.out.println("1. Create Room");
                System.out.println("2. Update Room");
                System.out.println("3. Delete Room");
                System.out.println("4. View Hotel Rooms");
                System.out.println("5. Filter Rooms");
                System.out.println("6. Find Available Rooms");
                System.out.println("0. Back");

                System.out.print("Choose option: ");
                int choice = Integer.parseInt(scanner.nextLine());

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

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void createRoom() {

        RoomRequestDTO dto = new RoomRequestDTO();

        System.out.print("Hotel ID: ");
        dto.setHotelId(scanner.nextLine());

        dto.setRoomType(readRoomType());

        System.out.print("Price per night: ");
        dto.setPricePerNight(new BigDecimal(scanner.nextLine()));

        System.out.print("Capacity: ");
        dto.setCapacity(Integer.parseInt(scanner.nextLine()));

        System.out.print("Description: ");
        dto.setDescription(scanner.nextLine());

        System.out.print("Amenities (comma separated): ");
        List<String> amenities =
                Arrays.stream(scanner.nextLine().split(","))
                        .map(String::trim)
                        .toList();

        dto.setAmenities(amenities);

        System.out.print("Area: ");
        dto.setArea(Double.parseDouble(scanner.nextLine()));

        RoomResponseDTO room = roomService.createRoom(dto);

        System.out.println("Room created. ID = " + room.getId());
    }

    private void updateRoom() {

        System.out.print("Room ID: ");
        String roomId = scanner.nextLine();

        RoomRequestDTO dto = new RoomRequestDTO();

        System.out.print("Hotel ID: ");
        dto.setHotelId(scanner.nextLine());

        dto.setRoomType(readRoomType());

        System.out.print("Price per night: ");
        dto.setPricePerNight(new BigDecimal(scanner.nextLine()));

        System.out.print("Capacity: ");
        dto.setCapacity(Integer.parseInt(scanner.nextLine()));

        System.out.print("Description: ");
        dto.setDescription(scanner.nextLine());

        System.out.print("Amenities (comma separated): ");
        dto.setAmenities(
                Arrays.stream(scanner.nextLine().split(","))
                        .map(String::trim)
                        .toList()
        );

        System.out.print("Area: ");
        dto.setArea(Double.parseDouble(scanner.nextLine()));

        roomService.updateRoom(roomId, dto);

        System.out.println("Room updated successfully.");
    }

    private void deleteRoom() {

        System.out.print("Room ID: ");
        String roomId = scanner.nextLine();

        roomService.deleteRoom(roomId);

        System.out.println("Room deleted successfully.");
    }

    private void viewHotelRooms() {

        System.out.print("Hotel ID: ");
        String hotelId = scanner.nextLine();

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<RoomResponseDTO> rooms = roomService.getHotelRooms(hotelId, page, size);

        printRooms(rooms);
    }

    private void filterRooms() {

        System.out.print("Room type (empty = skip): ");
        String typeInput = scanner.nextLine();

        RoomType roomType = typeInput.isBlank()
                        ? null
                        : RoomType.valueOf(typeInput);

        System.out.print("Capacity (empty = skip): ");
        String capacityInput = scanner.nextLine();

        Integer capacity = capacityInput.isBlank()
                        ? null
                        : Integer.parseInt(capacityInput);

        System.out.print("Min price (empty = skip): ");
        String minPriceInput = scanner.nextLine();

        BigDecimal minPrice = minPriceInput.isBlank()
                        ? null
                        : new BigDecimal(minPriceInput);

        System.out.print("Max price (empty = skip): ");
        String maxPriceInput = scanner.nextLine();

        BigDecimal maxPrice = maxPriceInput.isBlank()
                        ? null
                        : new BigDecimal(maxPriceInput);

        System.out.print("Search by amenities? (y/n): ");
        String amenityChoice = scanner.nextLine();

        String amenity = null;

        if (amenityChoice.equalsIgnoreCase("y")) {

            System.out.print("Enter amenity keyword: ");
            amenity = scanner.nextLine();
        }

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<RoomResponseDTO> result;

        if (amenity != null) {
            result = roomService.searchByAmenity(amenity, page, size);
        } else {
            result = roomService.filterRooms(
                    roomType,
                    capacity,
                    minPrice,
                    maxPrice,
                    page,
                    size
            );
        }

        printRooms(result);
    }

    private void findAvailableRooms() {

        System.out.print("Check-in date (yyyy-MM-dd): ");
        LocalDate checkIn = LocalDate.parse(scanner.nextLine());

        System.out.print("Check-out date (yyyy-MM-dd): ");
        LocalDate checkOut = LocalDate.parse(scanner.nextLine());

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<RoomResponseDTO> rooms = roomService.findAvailableRooms(checkIn, checkOut, page, size);

        printRooms(rooms);
    }

    private void printRooms(Page<RoomResponseDTO> rooms) {

        rooms.getContent().forEach(room ->
                System.out.printf(
                        "ID=%s | Hotel=%s | Type=%s | Price=%s | Capacity=%d%n",
                        room.getId(),
                        room.getHotelId(),
                        room.getRoomType(),
                        room.getPricePerNight(),
                        room.getCapacity()
                )
        );

        System.out.println(
                "\nPage " + (rooms.getNumber() + 1)
                        + " of " + rooms.getTotalPages()
        );

        System.out.println("Total rooms: " + rooms.getTotalElements());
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

            default -> throw new IllegalArgumentException("Invalid room type");
        };
    }
}