package com.example.hotelbooking.loyaltyStrategy;

import java.math.BigDecimal;

public interface LoyaltyDiscountStrategy {

    BigDecimal applyDiscount(BigDecimal amount);
}
