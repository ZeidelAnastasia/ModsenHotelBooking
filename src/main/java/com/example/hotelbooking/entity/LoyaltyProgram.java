package com.example.hotelbooking.entity;

import com.example.hotelbooking.entity.enums.LoyaltyTier;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Builder
@Setter
@Getter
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

    public void addPoints(int points){
        this.totalPoints += points;
    }
}
