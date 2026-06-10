package com.example.hotelbooking.mapper;

import com.example.hotelbooking.dto.LoyaltyResponseDTO;
import com.example.hotelbooking.entity.LoyaltyProgram;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoyaltyMapper {

    LoyaltyResponseDTO toDto(LoyaltyProgram loyaltyProgram);
}
