package com.example.hotelbooking.loyaltyStrategy;

import com.example.hotelbooking.entity.enums.LoyaltyTier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class GoldDiscountStrategy implements LoyaltyDiscountStrategy {

    @Value("${loyalty.discount.gold}")
    private Integer goldDiscount;

    @Override
    public LoyaltyTier getTier() {
        return LoyaltyTier.GOLD;
    }

    @Override
    public BigDecimal applyDiscount(
            BigDecimal amount
    ) {
        return amount.multiply(
                BigDecimal.valueOf(1-goldDiscount)
        );
    }
}
