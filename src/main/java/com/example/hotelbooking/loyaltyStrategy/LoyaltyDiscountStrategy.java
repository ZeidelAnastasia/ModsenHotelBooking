package com.example.hotelbooking.loyaltyStrategy;

import com.example.hotelbooking.enums.LoyaltyTier;

import java.math.BigDecimal;

public interface LoyaltyDiscountStrategy {

    LoyaltyTier getTier();

    BigDecimal applyDiscount(BigDecimal amount);
}
