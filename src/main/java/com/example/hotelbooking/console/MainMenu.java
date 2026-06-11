package com.example.hotelbooking.console;

import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.enums.UserRole;
import com.example.hotelbooking.exception.HotelBookingException;
import com.example.hotelbooking.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MainMenu {

    private final AuthenticationMenu authenticationMenu;

    private final AdminMenu adminMenu;
    private final ManagerMenu managerMenu;
    private final CustomerMenu customerMenu;

    private final UserContext userContext;

    public void start() {

        while (true) {

            try {

                boolean authenticated =
                        authenticationMenu.showMenu();

                if (!authenticated) {
                    System.out.println("Application closed.");
                    return;
                }

                User currentUser =
                        userContext.getCurrentUser();

                openRoleMenu(currentUser.getRole());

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

    private void openRoleMenu(UserRole role){

        switch (role) {

            case ADMIN -> adminMenu.start();

            case HOTEL_MANAGER -> managerMenu.start();

            case CUSTOMER -> customerMenu.start();

            default -> throw new HotelBookingException("Unsupported role: " + role
            );
        }
    }
}


