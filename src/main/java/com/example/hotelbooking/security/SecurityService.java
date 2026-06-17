package com.example.hotelbooking.security;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.entity.enums.UserRole;
import com.example.hotelbooking.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("securityService")
@RequiredArgsConstructor
public class SecurityService {

    private final UserContext userContext;
    private final HotelRepository hotelRepository;

    public boolean isAdmin() {

        return userContext.getCurrentUser() != null
                && userContext.getCurrentUser().getRole() == UserRole.ADMIN;
    }

    public boolean isManager() {

        return userContext.getCurrentUser() != null
                && userContext.getCurrentUser().getRole() == UserRole.HOTEL_MANAGER;
    }

    public boolean isCustomer() {

        return userContext.getCurrentUser() != null
                && userContext.getCurrentUser().getRole() == UserRole.CUSTOMER;
    }

    public boolean isAdminOrManager() {

        return isAdmin() || isManager();
    }

    public boolean canManageHotel(String hotelId) {

        User user = userContext.getCurrentUser();

        if (user.getRole() == UserRole.ADMIN) {
            return true;
        }

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElse(null);

        return hotel != null
                && hotel.getManagerId().equals(user.getId());
    }
}
