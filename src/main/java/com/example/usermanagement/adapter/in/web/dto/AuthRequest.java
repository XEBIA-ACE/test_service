package com.example.usermanagement.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Inbound DTO for authentication (login) requests.
 */
public record AuthRequest(

        @NotBlank @Email
        String email,

        @NotBlank
        String password
) {}
