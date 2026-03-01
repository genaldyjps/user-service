package com.eazystore.user_service.service.impl;

import com.eazystore.user_service.dto.UserRequestDto;
import com.eazystore.user_service.dto.UserResponseDto;
import com.eazystore.store_common.exception.DuplicateEmailException;
import com.eazystore.store_common.exception.UserNotFoundException;
import com.eazystore.user_service.mapper.UserMapper;
import com.eazystore.user_service.model.User;
import com.eazystore.user_service.repository.UserRepository;
import com.eazystore.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of {@link UserService} providing user CRUD operations
 * backed by MongoDB via {@link UserRepository}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserResponseDto> getAllUsers() {
        log.debug("Fetching all users");
        List<User> users = userRepository.findAll();
        log.debug("Found {} users", users.size());
        return userMapper.toResponseDtoList(users);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponseDto getUserById(String id) {
        log.debug("Fetching user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> UserNotFoundException.withId(id));
        return userMapper.toResponseDto(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponseDto createUser(UserRequestDto requestDto) {
        log.debug("Creating user with email: {}", requestDto.getEmail());

        // Check email uniqueness
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw DuplicateEmailException.withEmail(requestDto.getEmail());
        }

        User user = userMapper.toEntity(requestDto);
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("Created user with id: {}", savedUser.getId());
        return userMapper.toResponseDto(savedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponseDto updateUser(String id, UserRequestDto requestDto) {
        log.debug("Updating user with id: {}", id);

        // Verify user exists
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> UserNotFoundException.withId(id));

        // Check email uniqueness — allow if the email belongs to this same user
        if (!existingUser.getEmail().equals(requestDto.getEmail())
                && userRepository.existsByEmail(requestDto.getEmail())) {
            throw DuplicateEmailException.withEmail(requestDto.getEmail());
        }

        // Map updated fields from DTO
        User updatedUser = userMapper.toEntity(requestDto);
        updatedUser.setId(existingUser.getId());
        updatedUser.setCreatedAt(existingUser.getCreatedAt());
        updatedUser.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(updatedUser);
        log.info("Updated user with id: {}", savedUser.getId());
        return userMapper.toResponseDto(savedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteUser(String id) {
        log.debug("Deleting user with id: {}", id);
        if (!userRepository.existsById(id)) {
            throw UserNotFoundException.withId(id);
        }
        userRepository.deleteById(id);
        log.info("Deleted user with id: {}", id);
    }
}
