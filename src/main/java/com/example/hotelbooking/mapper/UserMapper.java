package com.example.hotelbooking.mapper;

import com.example.hotelbooking.dto.UserRequestDTO;
import com.example.hotelbooking.dto.UserResponseDTO;
import com.example.hotelbooking.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDTO toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    User toEntity(UserRequestDTO dto);
}
