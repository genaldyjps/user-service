package com.eazystore.user_service.service;

import com.eazystore.user_service.dto.UserRequestDto;
import com.eazystore.user_service.dto.UserResponseDto;

import java.util.List;

/**
 * Service interface defining user management operations.
 */
public interface UserService {

    /**
     * Retrieve all users.
     *
     * @return list of all users as response DTOs
     */
    List<UserResponseDto> getAllUsers();

    /**
     * Retrieve a single user by their ID.
     *
     * @param id the user's MongoDB ObjectId
     * @return the user as a response DTO
     * @throws com.eazystore.user_service.exception.UserNotFoundException if user is not found
     */
    UserResponseDto getUserById(String id);

    /**
     * Create a new user.
     *
     * @param requestDto the user data to create
     * @return the created user as a response DTO
     * @throws com.eazystore.user_service.exception.DuplicateEmailException if email already exists
     */
    UserResponseDto createUser(UserRequestDto requestDto);

    /**
     * Update an existing user.
     *
     * @param id         the ID of the user to update
     * @param requestDto the updated user data
     * @return the updated user as a response DTO
     * @throws com.eazystore.user_service.exception.UserNotFoundException   if user is not found
     * @throws com.eazystore.user_service.exception.DuplicateEmailException if new email belongs to another user
     */
    UserResponseDto updateUser(String id, UserRequestDto requestDto);

    /**
     * Delete a user by their ID.
     *
     * @param id the ID of the user to delete
     * @throws com.eazystore.user_service.exception.UserNotFoundException if user is not found
     */
    void deleteUser(String id);
}
