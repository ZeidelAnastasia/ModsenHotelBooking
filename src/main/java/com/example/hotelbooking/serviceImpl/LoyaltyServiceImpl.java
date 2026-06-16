package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.LoyaltyResponseDTO;
import com.example.hotelbooking.entity.LoyaltyProgram;
import com.example.hotelbooking.entity.enums.LoyaltyTier;
import com.example.hotelbooking.exception.HotelBookingException;
import com.example.hotelbooking.loyaltyStrategy.LoyaltyDiscountStrategy;
import com.example.hotelbooking.mapper.LoyaltyMapper;
import com.example.hotelbooking.repository.LoyaltyRepository;
import com.example.hotelbooking.service.LoyaltyService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoyaltyServiceImpl implements LoyaltyService {

    private final LoyaltyRepository loyaltyRepository;
    private final LoyaltyMapper loyaltyMapper;
    private final List<LoyaltyDiscountStrategy> strategyList;

    private Map<LoyaltyTier, LoyaltyDiscountStrategy> strategies;

    @Value("${loyalty.tier.silver}")
    private Integer silverTier;

    @Value("${loyalty.tier.gold}")
    private Integer goldTier;

    @Value("${loyalty.tier.platinum}")
    private Integer platinumTier;

    @PostConstruct
    public void init() {

        strategies = strategyList.stream().collect(Collectors.toMap(
                       LoyaltyDiscountStrategy::getTier,
                        Function.identity()
                ));
    }

    @Override
    public void updateTier(String userId) {

        LoyaltyProgram program = loyaltyRepository.findByUserId(userId)
                .orElseThrow(() -> new HotelBookingException("Loyalty program not found"));

        updateTier(program);

        loyaltyRepository.save(program);
    }

    @Override
    public LoyaltyResponseDTO getUserProgram(String userId) {

        LoyaltyProgram program = loyaltyRepository.findByUserId(userId)
                .orElseThrow(() -> new HotelBookingException("Loyalty program not found"));

        return loyaltyMapper.toDto(program);
    }

    @Override
    public void addPoints(String userId, BigDecimal bookingPrice) {

        LoyaltyProgram program = loyaltyRepository.findByUserId(userId)
                .orElseGet(() -> createProgram(userId));

        int points = bookingPrice.multiply(BigDecimal.valueOf(0.1))
                .setScale(0, RoundingMode.DOWN)
                .intValue();

        program.setTotalPoints(program.getTotalPoints() + points);

        program.setTotalSpent(program.getTotalSpent().add(bookingPrice));

        updateTier(program);

        loyaltyRepository.save(program);
    }

    @Override
    public BigDecimal applyDiscount(String userId, BigDecimal amount) {

        LoyaltyProgram program = loyaltyRepository.findByUserId(userId)
                .orElseGet(() -> createProgram(userId));

        LoyaltyDiscountStrategy strategy = strategies.get(program.getTier());

        return strategy.applyDiscount(amount);
    }

    private void updateTier(LoyaltyProgram program){
        BigDecimal totalSpent = program.getTotalSpent();

        if (totalSpent.compareTo(BigDecimal.valueOf(platinumTier)) >= 0){
            program.setTier(LoyaltyTier.PLATINUM);

        } else if (totalSpent.compareTo(BigDecimal.valueOf(goldTier)) >= 0){
            program.setTier(LoyaltyTier.GOLD);

        } else if (totalSpent.compareTo(BigDecimal.valueOf(silverTier)) >= 0) {
            program.setTier(LoyaltyTier.SILVER);

        } else program.setTier(LoyaltyTier.BRONZE);
    }

    private LoyaltyProgram createProgram(String userId){

        LoyaltyProgram program = LoyaltyProgram.builder()
                .userId(userId)
                .totalPoints(0)
                .totalSpent(BigDecimal.ZERO)
                .tier(LoyaltyTier.BRONZE)
                .build();

        return loyaltyRepository.save(program);
    }
}
