package com.example.hotelbooking.console;

import com.example.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerMenu {

    private final AuthService authService;

    private final BookingMenu bookingMenu;
    private final CancellationRequestMenu requestMenu;

    public void start(){

    }
}
