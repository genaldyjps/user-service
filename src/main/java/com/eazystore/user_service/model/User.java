package com.eazystore.user_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * User entity stored in the "users" MongoDB collection.
 * Contains user profile information with an embedded Address document.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    private String firstName;

    private String lastName;

    @Indexed(unique = true)
    private String email;

    private String phoneNumber;

    private UserRole role;

    /** Embedded address document (not a separate collection reference). */
    private Address address;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
