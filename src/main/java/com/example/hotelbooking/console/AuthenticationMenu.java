package com.example.hotelbooking.console;

import com.example.hotelbooking.dto.LoginDTO;
import com.example.hotelbooking.dto.UserRequestDTO;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.HotelBookingException;
import com.example.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class AuthenticationMenu {

    private final AuthService authService;

    private final Scanner scanner = new Scanner(System.in);

    public boolean showMenu() {

        while(true){

            try{

                System.out.println("\n===== AUTHENTICATION =====");
                System.out.println("1. Login");
                System.out.println("2. Register");
                System.out.println("0. Exit");

                System.out.print("Choose: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {

                    case 1 -> {
                        login();
                        return true;
                    }

                    case 2 -> register();

                    case 0 -> {
                        return false;
                    }

                    default -> System.out.println("Wrong option.");
                }

            } catch (HotelBookingException ex) {

                System.out.println(
                        ex.getMessage()
                );

            } catch (Exception ex) {

                System.out.println(
                        "Unexpected error occurred"
                );
            }
        }
    }

    private void login() {

        System.out.println("Username: ");
        String username = scanner.nextLine();

        System.out.println("Password: ");
        String password = scanner.nextLine();

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername(username);
        loginDTO.setPassword(password);

        authService.login(loginDTO);

        System.out.println("Login successful");
    }

    private void register() {

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        UserRequestDTO dto = new UserRequestDTO();
        dto.setUsername(username);
        dto.setEmail(email);
        dto.setPassword(password);

        authService.register(dto);

        System.out.println("Registration successful");
    }
}
