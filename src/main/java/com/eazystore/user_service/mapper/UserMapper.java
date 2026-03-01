package com.eazystore.user_service.mapper;

import com.eazystore.user_service.dto.AddressDetailsDto;
import com.eazystore.user_service.dto.UserRequestDto;
import com.eazystore.user_service.dto.UserResponseDto;
import com.eazystore.user_service.model.Address;
import com.eazystore.user_service.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting between User entities and DTOs.
 * Uses Spring component model for dependency injection.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Convert a UserRequestDto to a User entity.
     * Ignores id, createdAt, and updatedAt as they are set by the service layer.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(UserRequestDto dto);

    /**
     * Convert a User entity to a UserResponseDto.
     */
    UserResponseDto toResponseDto(User entity);

    /**
     * Convert a list of User entities to a list of UserResponseDtos.
     */
    List<UserResponseDto> toResponseDtoList(List<User> entities);

    /**
     * Convert an AddressDetailsDto to an Address entity.
     * Ignores id as it is auto-generated or not applicable for embedded documents.
     */
    @Mapping(target = "id", ignore = true)
    Address toAddress(AddressDetailsDto dto);

    /**
     * Convert an Address entity to an AddressDetailsDto.
     */
    AddressDetailsDto toAddressDto(Address address);
}
