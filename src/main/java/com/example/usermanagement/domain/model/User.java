package com.example.usermanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Core domain entity representing a registered user.
 * This is a pure POJO — no framework annotations.
 */
public class User {

    private final UUID id;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private UserStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public User(UUID id,
                String email,
                String passwordHash,
                String firstName,
                String lastName,
                UserStatus status,
                Instant createdAt,
                Instant updatedAt) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Factory method for creating a brand-new user. */
    public static User create(String email,
                              String passwordHash,
                              String firstName,
                              String lastName) {
        Instant now = Instant.now();
        return new User(UUID.randomUUID(), email, passwordHash,
                firstName, lastName, UserStatus.ACTIVE, now, now);
    }

    public void activate() {
        this.status = UserStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.status = UserStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    public boolean isActive() {
        return UserStatus.ACTIVE.equals(this.status);
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public UserStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    // ── Setters (package-private — mutated only through domain methods) ──────

    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
}
