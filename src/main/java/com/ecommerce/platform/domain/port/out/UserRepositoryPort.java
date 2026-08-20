package com.ecommerce.platform.domain.port.out;

import com.ecommerce.platform.domain.model.User;

import java.util.Optional;

/**
 * Outbound port (secondary port) for user persistence operations.
 *
 * <p>The domain layer depends on this interface; the concrete implementation
 * lives in the persistence adapter layer (e.g. {@code UserPersistenceAdapter}
 * backed by Spring Data JPA / MySQL).
 *
 * <p>All methods operate on the domain model {@link User} — never on JPA
 * entities or any other infrastructure type.
 */
public interface UserRepositoryPort {

    /**
     * Persists a new user or updates an existing one.
     *
     * @param user the domain user to save; must not be {@code null}
     * @return the saved user, potentially with an assigned {@code id}
     */
    User save(User user);

    /**
     * Looks up a user by their surrogate identifier.
     *
     * @param id the user's primary key
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findById(Long id);

    /**
     * Looks up a user by their unique username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findByUsername(String username);

    /**
     * Looks up a user by their e-mail address.
     *
     * @param email the e-mail address to search for
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findByEmail(String email);

    /**
     * Returns {@code true} if a user with the given username already exists.
     *
     * @param username the username to check
     * @return {@code true} if taken
     */
    boolean existsByUsername(String username);

    /**
     * Returns {@code true} if a user with the given e-mail address already exists.
     *
     * @param email the e-mail address to check
     * @return {@code true} if taken
     */
    boolean existsByEmail(String email);

    /**
     * Deletes the user identified by {@code id}.
     * If no user with that id exists the call is a no-op.
     *
     * @param id the user's primary key
     */
    void deleteById(Long id);

    /**
     * Looks up a user by their e-mail verification token.
     *
     * @param verificationToken the one-time token to search for
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findByVerificationToken(String verificationToken);
}
