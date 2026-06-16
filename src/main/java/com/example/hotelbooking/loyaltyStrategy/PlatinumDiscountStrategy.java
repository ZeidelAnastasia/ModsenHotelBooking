package com.example.hotelbooking.loyaltyStrategy;

import com.example.hotelbooking.entity.enums.LoyaltyTier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PlatinumDiscountStrategy implements LoyaltyDiscountStrategy {

    @Value("${loyalty.discount.platinum}")
    private Integer platinumDiscount;

    @Override
    public LoyaltyTier getTier() {
        return LoyaltyTier.PLATINUM;
    }

    @Override
    public BigDecimal applyDiscount(
            BigDecimal amount
    ) {
        return amount.multiply(
                BigDecimal.valueOf(1 - platinumDiscount)
        );
    }
}
