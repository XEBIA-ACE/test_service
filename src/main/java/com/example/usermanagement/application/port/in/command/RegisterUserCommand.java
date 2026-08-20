package com.example.usermanagement.application.port.in.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Immutable command object for the register-user use case.
 */
public record RegisterUserCommand(

        @NotBlank @Email
        String email,

        @NotBlank @Size(min = 8, max = 128)
        String rawPassword,

        @NotBlank @Size(max = 100)
        String firstName,

        @NotBlank @Size(max = 100)
        String lastName
) {}
