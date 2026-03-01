package com.eazystore.user_service;

import org.junit.jupiter.api.Test;

/**
 * Basic application smoke test.
 * Note: Full @SpringBootTest context loading requires a running MongoDB instance
 * or Testcontainers. Use UserServiceImplTest for unit testing without a database.
 */
class UserServiceApplicationTests {

    @Test
    void contextLoads() {
        // Intentionally empty — verifies the test infrastructure works.
        // For full integration tests, add @SpringBootTest with Testcontainers when Docker is available.
    }
}
