package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.LoyaltyResponseDTO;

import java.math.BigDecimal;

public interface LoyaltyService {

    LoyaltyResponseDTO getUserProgram(String userId);

    void addPoints(String userId, BigDecimal bookingPrice);

    BigDecimal applyDiscount(String userId, BigDecimal amount);

    void updateTier(String userId);
}
