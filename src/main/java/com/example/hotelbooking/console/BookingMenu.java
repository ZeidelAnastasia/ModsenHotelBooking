package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.BookingRequestDTO;
import com.example.hotelbooking.dto.BookingResponseDTO;
import com.example.hotelbooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class BookingMenu {

    private final BookingService bookingService;

    private final Scanner scanner = new Scanner(System.in);

    public void customerMenu() {

        while (true) {

            try {

                System.out.println("\n===== BOOKINGS =====");
                System.out.println("1. Create Booking");
                System.out.println("2. My Bookings");
                System.out.println("3. Request Cancellation");
                System.out.println("0. Back");

                System.out.print("Choose option: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> createBooking();

                    case 2 -> showMyBookings();

                    case 3 -> requestCancellation();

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

    public void managerMenu() {

        while (true) {

            try {

                System.out.println("\n===== MANAGER BOOKINGS =====");
                System.out.println("1. View Hotel Bookings");
                System.out.println("2. Confirm Booking");
                System.out.println("3. Complete Booking");
                System.out.println("0. Back");

                System.out.print("Choose option: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> showManagerBookings();

                    case 2 -> confirmBooking();

                    case 3 -> completeBooking();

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

    private void createBooking() {

        BookingRequestDTO dto = new BookingRequestDTO();

        System.out.print("Room ID: ");
        dto.setRoomId(scanner.nextLine());

        System.out.print("Check-in date (yyyy-MM-dd): ");
        dto.setCheckInDate(java.time.LocalDate.parse(scanner.nextLine()));

        System.out.print("Check-out date (yyyy-MM-dd): ");
        dto.setCheckOutDate(java.time.LocalDate.parse(scanner.nextLine()));

        BookingResponseDTO booking = bookingService.createBooking(dto);

        System.out.println("Booking created successfully. ID = " + booking.getId());
    }

    private void showMyBookings() {

        List<BookingResponseDTO> bookings = bookingService.getMyBookings();

        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        bookings.forEach(this::printBooking);
    }

    private void requestCancellation() {

        System.out.print("Booking ID: ");
        String bookingId = scanner.nextLine();

        bookingService.requestCancellation(bookingId);

        System.out.println("Cancellation request sent.");
    }

    private void showManagerBookings() {

        List<BookingResponseDTO> bookings =
                bookingService.getManagerBookings();

        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        bookings.forEach(this::printBooking);
    }

    private void confirmBooking() {

        System.out.print("Booking ID: ");
        String bookingId = scanner.nextLine();

        bookingService.confirmBooking(bookingId);

        System.out.println("Booking confirmed.");
    }

    private void completeBooking() {

        System.out.print("Booking ID: ");
        String bookingId = scanner.nextLine();

        bookingService.completeBooking(bookingId);

        System.out.println("Booking completed.");
    }

    private void printBooking(BookingResponseDTO b) {

        System.out.printf(
                "ID=%s | User=%s | Room=%s | Status=%s%n",
                b.getId(),
                b.getUserId(),
                b.getRoomId(),
                b.getStatus()
        );
    }
}
