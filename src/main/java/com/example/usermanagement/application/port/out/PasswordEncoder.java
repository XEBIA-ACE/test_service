package com.example.usermanagement.application.port.out;

/**
 * Outbound port — password hashing and verification.
 */
public interface PasswordEncoder {

    /**
     * Encodes a raw password.
     *
     * @param rawPassword plain-text password
     * @return BCrypt hash
     */
    String encode(String rawPassword);

    /**
     * Verifies a raw password against a stored hash.
     *
     * @param rawPassword plain-text password
     * @param encodedPassword stored hash
     * @return {@code true} if they match
     */
    boolean matches(String rawPassword, String encodedPassword);
}
