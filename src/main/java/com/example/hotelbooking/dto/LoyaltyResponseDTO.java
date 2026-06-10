package com.example.hotelbooking.dto;

import com.example.hotelbooking.enums.LoyaltyTier;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class LoyaltyResponseDTO {

    private String userId;

    private Integer totalPoints;

    private LoyaltyTier tier;

    private BigDecimal totalSpent;
}
