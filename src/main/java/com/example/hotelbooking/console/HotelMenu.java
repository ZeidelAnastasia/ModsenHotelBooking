package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.HotelRequestDTO;
import com.example.hotelbooking.dto.HotelResponseDTO;
import com.example.hotelbooking.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class HotelMenu {

    private final HotelService hotelService;

    private final Scanner scanner = new Scanner(System.in);

    public void start() {

        while (true) {

            try {

                System.out.println("\n===== HOTEL MANAGEMENT =====");
                System.out.println("1. Create hotel");
                System.out.println("2. Update hotel");
                System.out.println("3. Delete hotel");
                System.out.println("4. View hotels");
                System.out.println("0. Back");

                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> createHotel();

                    case 2 -> updateHotel();

                    case 3 -> deleteHotel();

                    case 4 -> showHotels();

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

    private void createHotel() {

        System.out.print("Name: ");
        String name = scanner.nextLine();

        System.out.print("City: ");
        String city = scanner.nextLine();

        System.out.print("Country: ");
        String country = scanner.nextLine();

        System.out.print("Address: ");
        String address = scanner.nextLine();

        System.out.print("Manager ID: ");
        String managerId = scanner.nextLine();

        HotelRequestDTO dto = new HotelRequestDTO(
                name,
                city,
                country,
                address,
                managerId
        );

        HotelResponseDTO hotel = hotelService.createHotel(dto);

        System.out.println("Hotel created. ID = " + hotel.id());
    }

    private void updateHotel() {

        System.out.print("Hotel ID: ");
        String hotelId = scanner.nextLine();

        System.out.print("Name: ");
        String name = scanner.nextLine();

        System.out.print("City: ");
        String city = scanner.nextLine();

        System.out.print("Country: ");
        String country = scanner.nextLine();

        System.out.print("Address: ");
        String address = scanner.nextLine();

        System.out.print("Manager ID: ");
        String managerId = scanner.nextLine();

        HotelRequestDTO dto = new HotelRequestDTO(
                name,
                city,
                country,
                address,
                managerId
        );

        hotelService.updateHotel(hotelId, dto);

        System.out.println("Hotel updated.");
    }

    private void deleteHotel() {

        System.out.print("Hotel ID: ");
        String hotelId = scanner.nextLine();

        hotelService.deleteHotel(hotelId);

        System.out.println("Hotel deleted.");
    }

    private void showHotels() {

        System.out.print("Page: ");
        int page = Integer.parseInt(scanner.nextLine());

        System.out.print("Size: ");
        int size = Integer.parseInt(scanner.nextLine());

        Page<HotelResponseDTO> hotels = hotelService.searchHotels(
                null,
                null,
                null,
                page,
                size,
                "name"
        );

        hotels.getContent().forEach(hotel ->
                System.out.printf(
                        "ID=%s | %s | %s, %s | Rating=%.2f%n",
                        hotel.id(),
                        hotel.name(),
                        hotel.city(),
                        hotel.country(),
                        hotel.rating()
                )
        );

        System.out.println("\nPage: "
                + (hotels.getNumber() + 1)
                + "/" + hotels.getTotalPages());

        System.out.println("Total hotels: "
                + hotels.getTotalElements());
    }
}
