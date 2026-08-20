package com.example.usermanagement.application.port.in.command;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Immutable command object for the authenticate-user use case.
 */
public record AuthenticateUserCommand(

        @NotBlank @Email
        String email,

        @NotBlank
        String rawPassword
) {}
