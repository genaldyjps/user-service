package com.eazystore.user_service.controller;

import com.eazystore.user_service.dto.UserRequestDto;
import com.eazystore.user_service.dto.UserResponseDto;
import com.eazystore.user_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST controller exposing user management endpoints.
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Retrieve all users.
     *
     * @return 200 OK with list of users
     */
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        log.debug("GET /api/users - fetching all users");
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Retrieve a single user by ID.
     *
     * @param id the user's MongoDB ObjectId
     * @return 200 OK with the user, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable String id) {
        log.debug("GET /api/users/{} - fetching user", id);
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Create a new user.
     *
     * @param requestDto the validated user request body
     * @return 201 CREATED with the created user and Location header
     */
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto requestDto) {
        log.debug("POST /api/users - creating user with email: {}", requestDto.getEmail());
        UserResponseDto createdUser = userService.createUser(requestDto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    /**
     * Update an existing user.
     *
     * @param id         the ID of the user to update
     * @param requestDto the validated updated user data
     * @return 200 OK with the updated user
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable String id,
                                                      @Valid @RequestBody UserRequestDto requestDto) {
        log.debug("PUT /api/users/{} - updating user", id);
        UserResponseDto updatedUser = userService.updateUser(id, requestDto);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Delete a user by ID.
     *
     * @param id the ID of the user to delete
     * @return 204 NO CONTENT on success, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        log.debug("DELETE /api/users/{} - deleting user", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
