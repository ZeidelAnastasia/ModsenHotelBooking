package com.example.hotelbooking.loyaltyStrategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PlatinumDiscountStrategy
        implements LoyaltyDiscountStrategy {

    @Override
    public BigDecimal applyDiscount(
            BigDecimal amount
    ) {
        return amount.multiply(
                BigDecimal.valueOf(0.80)
        );
    }
}
