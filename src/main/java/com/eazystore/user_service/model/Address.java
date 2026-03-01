package com.eazystore.user_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Address entity representing a physical address.
 * Stored as an embedded document within the User collection or as a standalone document.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document
public class Address {

    @Id
    private String id;

    private String street;

    private String city;

    private String state;

    private String zipCode;

    private String country;
}
