package com.ecommerce.platform.adapter.out.persistence.mysql;

import com.ecommerce.platform.domain.model.User;
import com.ecommerce.platform.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Outbound persistence adapter that implements {@link UserRepositoryPort} using
 * Spring Data JPA backed by MySQL.
 *
 * <p>This class is responsible for:
 * <ul>
 *   <li>Mapping between the domain model {@link User} and the JPA entity
 *       {@link UserEntity}.</li>
 *   <li>Delegating actual database operations to {@link UserJpaRepository}.</li>
 * </ul>
 *
 * <p>No business logic belongs here — only translation and delegation.
 */
@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final UserJpaRepository userJpaRepository;

    // -----------------------------------------------------------------------
    // UserRepositoryPort implementation
    // -----------------------------------------------------------------------

    @Override
    public User save(User user) {
        UserEntity entity = toEntity(user);
        UserEntity saved = userJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<User> findByVerificationToken(String token) {
        return userJpaRepository.findByVerificationToken(token).map(this::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    @Override
    public void deleteById(Long id) {
        userJpaRepository.deleteById(id);
    }

    // -----------------------------------------------------------------------
    // Mapping helpers
    // -----------------------------------------------------------------------

    /**
     * Converts a domain {@link User} to a JPA {@link UserEntity}.
     *
     * @param user the domain model; must not be {@code null}
     * @return the corresponding JPA entity
     */
    private UserEntity toEntity(User user) {
        return UserEntity.builder()
                .id(user.getId())
                .username(user.getUsername())
                .passwordHash(user.getPasswordHash())
                .email(user.getEmail())
                .emailVerified(user.isEmailVerified())
                .verificationToken(user.getVerificationToken())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * Converts a JPA {@link UserEntity} to a domain {@link User}.
     *
     * @param entity the JPA entity; must not be {@code null}
     * @return the corresponding domain model
     */
    private User toDomain(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .passwordHash(entity.getPasswordHash())
                .email(entity.getEmail())
                .emailVerified(entity.isEmailVerified())
                .verificationToken(entity.getVerificationToken())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
