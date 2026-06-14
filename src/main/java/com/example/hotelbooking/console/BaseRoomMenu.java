package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.RoomResponseDTO;
import com.example.hotelbooking.enums.RoomType;
import com.example.hotelbooking.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

@RequiredArgsConstructor
public abstract class BaseRoomMenu {

    protected final RoomService roomService;

    protected final Scanner scanner = new Scanner(System.in);

    protected void viewHotelRooms() {

        System.out.print("Hotel ID: ");
        String hotelId = scanner.nextLine();

        System.out.println("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.println("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<RoomResponseDTO> rooms = roomService.getHotelRooms(
                hotelId,
                page,
                size
        );

        printRooms(rooms);
    }

    protected void filterRooms() {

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

        Page<RoomResponseDTO> result;

        System.out.print("Amenity (empty = skip): ");
        String amenity = scanner.nextLine();

        if (amenity.isBlank()) {
            amenity = null;
        }

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        result = roomService.filterRooms(
                roomType,
                capacity,
                minPrice,
                maxPrice,
                amenity,
                page,
                size
        );

        printRooms(result);
    }

    protected void findAvailableRooms() {

        System.out.print("Check-in date (yyyy-mm-dd): ");
        LocalDate checkIn = LocalDate.parse(scanner.nextLine());

        System.out.print("Check-out date (yyyy-mm-dd): ");
        LocalDate checkOut = LocalDate.parse(scanner.nextLine());

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<RoomResponseDTO> rooms = roomService.findAvailableRooms(
                checkIn,
                checkOut,
                page,
                size
        );

        printRooms(rooms);
    }

    protected void printRooms(Page<RoomResponseDTO> rooms) {

        rooms.getContent().forEach(room -> System.out.printf(
                "Id=%s | Hotel=%s | Type=%s | Price=%s | Capacity=%d%n",
                room.getId(),
                room.getHotelId(),
                room.getRoomType(),
                room.getPricePerNight(),
                room.getCapacity()
        ));

        System.out.println("\nPage "
        + (rooms.getNumber() + 1)
        + " of "
        + rooms.getTotalPages()
        );

        System.out.println("Total rooms: " + rooms.getTotalElements());
    }
}
