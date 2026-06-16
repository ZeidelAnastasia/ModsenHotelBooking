package com.example.hotelbooking.dto;

import com.example.hotelbooking.entity.enums.LoyaltyTier;

import java.math.BigDecimal;

public record LoyaltyResponseDTO(
        String userId,
        Integer totalPoints,
        LoyaltyTier tier,
        BigDecimal totalSpent
) {
}
