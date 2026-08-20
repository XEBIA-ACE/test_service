package com.example.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the User Management Service.
 *
 * <p>Follows hexagonal architecture (ports and adapters):
 * <ul>
 *   <li>domain      — pure business entities and rules</li>
 *   <li>application — use-case orchestration and port interfaces</li>
 *   <li>adapter.in  — inbound adapters (REST controllers)</li>
 *   <li>adapter.out — outbound adapters (JPA repositories, token providers)</li>
 * </ul>
 */
@SpringBootApplication
public class UserManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserManagementApplication.class, args);
    }
}
