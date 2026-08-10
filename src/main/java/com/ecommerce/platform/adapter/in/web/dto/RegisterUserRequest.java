package com.ecommerce.platform.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Inbound DTO for the user-registration endpoint.
 *
 * <p>Bean Validation annotations are applied here so that the controller can
 * delegate constraint checking to the framework via {@code @Valid} before the
 * request reaches the domain layer.
 *
 * @param username  desired username; 3–50 characters, must not be blank
 * @param password  raw (plain-text) password; 8–100 characters
 * @param email     valid e-mail address
 */
public record RegisterUserRequest(

        @NotBlank(message = "Username must not be blank")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,

        @NotBlank(message = "Password must not be blank")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        String password,

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be a valid email address")
        String email
) {}
