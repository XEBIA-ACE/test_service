package com.example.usermanagement.adapter.in.web.dto;

import com.example.usermanagement.domain.model.User;

import java.time.Instant;
import java.util.UUID;

/**
 * Outbound DTO representing a user in API responses.
 */
public record UserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String status,
        Instant createdAt
) {

    /**
     * Maps a domain {@link User} to a {@link UserResponse}.
     *
     * @param user domain entity
     * @return response DTO
     */
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getStatus().name(),
                user.getCreatedAt()
        );
    }
}
