package com.example.hotelbooking.console;

import com.example.hotelbooking.entity.CancellationRequest;
import com.example.hotelbooking.service.CancellationRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class CancellationRequestMenu {

    private final CancellationRequestService requestService;

    private final Scanner scanner = new Scanner(System.in);

    public void customerMenu() {

        while (true) {

            try {

                System.out.println("\n===== CANCELLATION REQUESTS =====");
                System.out.println("1. Create Cancellation Request");
                System.out.println("0. Back");

                System.out.print("Choose option: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> createRequest();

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

                System.out.println("\n===== CANCELLATION REQUESTS =====");
                System.out.println("1. View Pending Requests");
                System.out.println("2. Approve Request");
                System.out.println("3. Reject Request");
                System.out.println("0. Back");

                System.out.print("Choose option: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> viewPending();

                    case 2 -> approve();

                    case 3 -> reject();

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

    private void createRequest() {

        System.out.print("Booking ID: ");
        String bookingId = scanner.nextLine();

        CancellationRequest request =
                requestService.createRequest(bookingId);

        System.out.println("Request created. ID = " + request.getId());
    }

    private void viewPending() {

        List<CancellationRequest> requests =
                requestService.getPendingRequest();

        if (requests.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }

        requests.forEach(this::printRequest);
    }

    private void approve() {

        System.out.print("Request ID: ");
        String requestId = scanner.nextLine();

        requestService.approveRequest(requestId);

        System.out.println("Request approved. Booking cancelled.");
    }

    private void reject() {

        System.out.print("Request ID: ");
        String requestId = scanner.nextLine();

        requestService.rejectRequest(requestId);

        System.out.println("Request rejected.");
    }

    private void printRequest(CancellationRequest r) {

        System.out.printf(
                "ID=%s | Booking=%s | User=%s | Status=%s | Date=%s%n",
                r.getId(),
                r.getBookingId(),
                r.getUserId(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}
