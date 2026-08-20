package com.ecommerce.platform.adapter.out.persistence.mysql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link UserEntity}.
 *
 * <p>This interface is an infrastructure concern and must <em>not</em> be
 * injected directly into domain services. Domain services depend on the
 * {@link com.ecommerce.platform.domain.port.out.UserRepositoryPort} outbound
 * port; the {@link UserPersistenceAdapter} bridges the two.
 */
@Repository
public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    /**
     * Finds a user by their unique username.
     *
     * @param username the username to search for
     * @return an {@link Optional} containing the entity, or empty if not found
     */
    Optional<UserEntity> findByUsername(String username);

    /**
     * Finds a user by their unique e-mail address.
     *
     * @param email the e-mail address to search for
     * @return an {@link Optional} containing the entity, or empty if not found
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * Finds a user by their e-mail verification token.
     *
     * @param verificationToken the token to search for
     * @return an {@link Optional} containing the entity, or empty if not found
     */
    Optional<UserEntity> findByVerificationToken(String verificationToken);

    /**
     * Checks whether a user with the given username already exists.
     *
     * @param username the username to check
     * @return {@code true} if a user with that username exists
     */
    boolean existsByUsername(String username);

    /**
     * Checks whether a user with the given e-mail address already exists.
     *
     * @param email the e-mail address to check
     * @return {@code true} if a user with that e-mail exists
     */
    boolean existsByEmail(String email);
}
