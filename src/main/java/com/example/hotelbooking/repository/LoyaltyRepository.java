package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.LoyaltyProgram;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface LoyaltyRepository
        extends MongoRepository<LoyaltyProgram, String> {

    Optional<LoyaltyProgram> findByUserId(
            String userId
    );
}
