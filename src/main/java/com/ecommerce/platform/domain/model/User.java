package com.ecommerce.platform.domain.model;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Core domain model representing a registered user of the platform.
 *
 * <p>This is a pure domain object with no framework dependencies. It encapsulates
 * all user-related business rules and invariants.
 */
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

    /** Unique surrogate identifier (assigned by persistence layer). */
    @EqualsAndHashCode.Include
    private Long id;

    /** Unique human-readable identifier chosen by the user. */
    private String username;

    /**
     * Hashed password. The domain model stores only the encoded form;
     * encoding is the responsibility of the registration service.
     */
    private String passwordHash;

    /** Contact e-mail address. Must be unique across all users. */
    private String email;

    /**
     * Indicates whether the user has confirmed ownership of the supplied
     * e-mail address via the verification flow.
     */
    @Builder.Default
    private boolean emailVerified = false;

    /**
     * One-time token sent to the user's e-mail address to verify ownership.
     * Set to {@code null} once the verification is complete.
     */
    private String verificationToken;

    /** Timestamp at which the account was created (UTC). */
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Timestamp of the most recent account update (UTC). */
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    // -----------------------------------------------------------------------
    // Domain behaviour
    // -----------------------------------------------------------------------

    /**
     * Marks the user's e-mail address as verified and records the update time.
     */
    public void verifyEmail() {
        this.emailVerified = true;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Replaces the stored password hash and records the update time.
     *
     * @param newPasswordHash BCrypt (or equivalent) encoded password
     */
    public void changePassword(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash must not be blank");
        }
        this.passwordHash = newPasswordHash;
        this.updatedAt = LocalDateTime.now();
    }
}
