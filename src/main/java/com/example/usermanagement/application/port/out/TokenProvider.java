package com.example.usermanagement.application.port.out;

import com.example.usermanagement.domain.model.User;

/**
 * Outbound port — token generation and validation.
 */
public interface TokenProvider {

    /**
     * Generates a signed JWT access token for the given user.
     *
     * @param user authenticated user
     * @return signed JWT string
     */
    String generateToken(User user);

    /**
     * Validates a JWT token and returns the subject (user ID) if valid.
     *
     * @param token JWT string
     * @return subject claim (user UUID as string)
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    String validateTokenAndGetSubject(String token);
}
