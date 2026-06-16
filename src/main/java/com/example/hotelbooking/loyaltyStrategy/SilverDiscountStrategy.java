package com.example.hotelbooking.loyaltyStrategy;

import com.example.hotelbooking.entity.enums.LoyaltyTier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SilverDiscountStrategy implements LoyaltyDiscountStrategy {

    @Override
    public LoyaltyTier getTier() {
        return LoyaltyTier.SILVER;
    }

    @Override
    public BigDecimal applyDiscount(
            BigDecimal amount
    ) {
        return amount.multiply(
                BigDecimal.valueOf(0.95)
        );
    }
}
