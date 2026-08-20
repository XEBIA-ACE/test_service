package com.example.usermanagement.application.port.out;

import com.example.usermanagement.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Outbound port — persistence operations for {@link User}.
 */
public interface UserRepository {

    /**
     * Persists a new or updated user.
     *
     * @param user the user to save
     * @return the saved user (may include generated fields)
     */
    User save(User user);

    /**
     * Finds a user by their unique identifier.
     *
     * @param id user UUID
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findById(UUID id);

    /**
     * Finds a user by their e-mail address.
     *
     * @param email e-mail address
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findByEmail(String email);

    /**
     * Returns {@code true} if a user with the given e-mail already exists.
     *
     * @param email e-mail address
     * @return existence flag
     */
    boolean existsByEmail(String email);
}
