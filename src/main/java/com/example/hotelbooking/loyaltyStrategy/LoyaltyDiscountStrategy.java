package com.example.hotelbooking.loyaltyStrategy;

import com.example.hotelbooking.entity.enums.LoyaltyTier;

import java.math.BigDecimal;

public interface LoyaltyDiscountStrategy {

    LoyaltyTier getTier();

    BigDecimal applyDiscount(BigDecimal amount);
}
