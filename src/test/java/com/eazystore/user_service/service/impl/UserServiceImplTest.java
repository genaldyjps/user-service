package com.eazystore.user_service.service.impl;

import com.eazystore.user_service.dto.AddressDetailsDto;
import com.eazystore.user_service.dto.UserRequestDto;
import com.eazystore.user_service.dto.UserResponseDto;
import com.eazystore.store_common.exception.DuplicateEmailException;
import com.eazystore.store_common.exception.UserNotFoundException;
import com.eazystore.user_service.mapper.UserMapper;
import com.eazystore.user_service.model.Address;
import com.eazystore.user_service.model.User;
import com.eazystore.user_service.model.UserRole;
import com.eazystore.user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserServiceImpl}.
 * Uses Mockito to mock repository and mapper dependencies.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserRequestDto testRequestDto;
    private UserResponseDto testResponseDto;
    private Address testAddress;
    private AddressDetailsDto testAddressDto;

    @BeforeEach
    void setUp() {
        testAddress = Address.builder()
                .street("123 Main St")
                .city("Springfield")
                .state("IL")
                .zipCode("62704")
                .country("US")
                .build();

        testAddressDto = AddressDetailsDto.builder()
                .street("123 Main St")
                .city("Springfield")
                .state("IL")
                .zipCode("62704")
                .country("US")
                .build();

        testUser = User.builder()
                .id("64a7f8b2e1234567890abcde")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .role(UserRole.USER)
                .address(testAddress)
                .createdAt(LocalDateTime.of(2025, 1, 15, 10, 30, 0))
                .updatedAt(null)
                .build();

        testRequestDto = UserRequestDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .role(UserRole.USER)
                .address(testAddressDto)
                .build();

        testResponseDto = UserResponseDto.builder()
                .id("64a7f8b2e1234567890abcde")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .role(UserRole.USER)
                .address(testAddressDto)
                .createdAt(LocalDateTime.of(2025, 1, 15, 10, 30, 0))
                .updatedAt(null)
                .build();
    }

    // ========================================================================
    // getAllUsers tests
    // ========================================================================

    @Test
    @DisplayName("getAllUsers - should return list of users when users exist")
    void testGetAllUsers_Success() {
        // Arrange
        List<User> users = List.of(testUser);
        List<UserResponseDto> expectedDtos = List.of(testResponseDto);

        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toResponseDtoList(users)).thenReturn(expectedDtos);

        // Act
        List<UserResponseDto> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testResponseDto, result.get(0));
        verify(userRepository).findAll();
        verify(userMapper).toResponseDtoList(users);
    }

    @Test
    @DisplayName("getAllUsers - should return empty list when no users exist")
    void testGetAllUsers_EmptyList() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        when(userMapper.toResponseDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        // Act
        List<UserResponseDto> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRepository).findAll();
        verify(userMapper).toResponseDtoList(Collections.emptyList());
    }

    // ========================================================================
    // getUserById tests
    // ========================================================================

    @Test
    @DisplayName("getUserById - should return user when found")
    void testGetUserById_Success() {
        // Arrange
        String userId = "64a7f8b2e1234567890abcde";
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.toResponseDto(testUser)).thenReturn(testResponseDto);

        // Act
        UserResponseDto result = userService.getUserById(userId);

        // Assert
        assertNotNull(result);
        assertEquals(testResponseDto.getId(), result.getId());
        assertEquals(testResponseDto.getEmail(), result.getEmail());
        verify(userRepository).findById(userId);
        verify(userMapper).toResponseDto(testUser);
    }

    @Test
    @DisplayName("getUserById - should throw UserNotFoundException when user not found")
    void testGetUserById_NotFound() {
        // Arrange
        String userId = "nonexistent-id";
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(userId)
        );

        assertEquals("User not found with id: nonexistent-id", exception.getMessage());
        verify(userRepository).findById(userId);
        verify(userMapper, never()).toResponseDto(any(User.class));
    }

    // ========================================================================
    // createUser tests
    // ========================================================================

    @Test
    @DisplayName("createUser - should create user successfully when email is unique")
    void testCreateUser_Success() {
        // Arrange
        when(userRepository.existsByEmail(testRequestDto.getEmail())).thenReturn(false);
        when(userMapper.toEntity(testRequestDto)).thenReturn(testUser);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toResponseDto(testUser)).thenReturn(testResponseDto);

        // Act
        UserResponseDto result = userService.createUser(testRequestDto);

        // Assert
        assertNotNull(result);
        assertEquals(testResponseDto.getEmail(), result.getEmail());
        verify(userRepository).existsByEmail(testRequestDto.getEmail());
        verify(userMapper).toEntity(testRequestDto);
        verify(userRepository).save(any(User.class));
        verify(userMapper).toResponseDto(testUser);
    }

    @Test
    @DisplayName("createUser - should throw DuplicateEmailException when email already exists")
    void testCreateUser_DuplicateEmail() {
        // Arrange
        when(userRepository.existsByEmail(testRequestDto.getEmail())).thenReturn(true);

        // Act & Assert
        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> userService.createUser(testRequestDto)
        );

        assertTrue(exception.getMessage().contains(testRequestDto.getEmail()));
        verify(userRepository).existsByEmail(testRequestDto.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    // ========================================================================
    // updateUser tests
    // ========================================================================

    @Test
    @DisplayName("updateUser - should update user successfully")
    void testUpdateUser_Success() {
        // Arrange
        String userId = "64a7f8b2e1234567890abcde";
        User mappedUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1234567890")
                .role(UserRole.USER)
                .address(testAddress)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.toEntity(testRequestDto)).thenReturn(mappedUser);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            // Verify updatedAt was set
            assertNotNull(saved.getUpdatedAt(), "updatedAt should be set on update");
            assertNotNull(saved.getCreatedAt(), "createdAt should be preserved from existing user");
            assertEquals(userId, saved.getId(), "ID should be preserved from existing user");
            return saved;
        });
        when(userMapper.toResponseDto(any(User.class))).thenReturn(testResponseDto);

        // Act
        UserResponseDto result = userService.updateUser(userId, testRequestDto);

        // Assert
        assertNotNull(result);
        verify(userRepository).findById(userId);
        verify(userMapper).toEntity(testRequestDto);
        verify(userRepository).save(any(User.class));
        verify(userMapper).toResponseDto(any(User.class));
    }

    @Test
    @DisplayName("updateUser - should throw UserNotFoundException when user not found")
    void testUpdateUser_NotFound() {
        // Arrange
        String userId = "nonexistent-id";
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.updateUser(userId, testRequestDto)
        );

        assertEquals("User not found with id: nonexistent-id", exception.getMessage());
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("updateUser - should throw DuplicateEmailException when new email belongs to another user")
    void testUpdateUser_DuplicateEmail() {
        // Arrange
        String userId = "64a7f8b2e1234567890abcde";

        // Existing user has a different email than what the request DTO provides
        User existingUser = User.builder()
                .id(userId)
                .firstName("John")
                .lastName("Doe")
                .email("old.email@example.com") // different from request DTO
                .phoneNumber("+1234567890")
                .role(UserRole.USER)
                .address(testAddress)
                .createdAt(LocalDateTime.of(2025, 1, 15, 10, 30, 0))
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        // The new email (from testRequestDto) already belongs to another user
        when(userRepository.existsByEmail(testRequestDto.getEmail())).thenReturn(true);

        // Act & Assert
        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> userService.updateUser(userId, testRequestDto)
        );

        assertTrue(exception.getMessage().contains(testRequestDto.getEmail()));
        verify(userRepository).findById(userId);
        verify(userRepository).existsByEmail(testRequestDto.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    // ========================================================================
    // deleteUser tests
    // ========================================================================

    @Test
    @DisplayName("deleteUser - should delete user successfully when user exists")
    void testDeleteUser_Success() {
        // Arrange
        String userId = "64a7f8b2e1234567890abcde";
        when(userRepository.existsById(userId)).thenReturn(true);
        doNothing().when(userRepository).deleteById(userId);

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("deleteUser - should throw UserNotFoundException when user not found")
    void testDeleteUser_NotFound() {
        // Arrange
        String userId = "nonexistent-id";
        when(userRepository.existsById(userId)).thenReturn(false);

        // Act & Assert
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.deleteUser(userId)
        );

        assertEquals("User not found with id: nonexistent-id", exception.getMessage());
        verify(userRepository).existsById(userId);
        verify(userRepository, never()).deleteById(any(String.class));
    }
}
