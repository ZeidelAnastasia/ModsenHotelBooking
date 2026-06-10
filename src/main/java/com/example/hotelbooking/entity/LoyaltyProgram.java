package com.example.hotelbooking.entity;

import com.example.hotelbooking.enums.LoyaltyTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "loyalty_programs")
public class LoyaltyProgram {

    @Id
    private String id;

    private String userId;

    private Integer totalPoints;

    private LoyaltyTier tier;

    private BigDecimal totalSpent;
}
