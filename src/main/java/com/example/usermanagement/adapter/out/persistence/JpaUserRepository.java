package com.example.usermanagement.adapter.out.persistence;

import com.example.usermanagement.application.port.out.UserRepository;
import com.example.usermanagement.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA-backed outbound adapter — production implementation of {@link UserRepository}.
 *
 * <p>TODO: Implement using Spring Data JPA when a relational database is provisioned.
 * Replace {@link InMemoryUserRepository} with this class in the Spring context by
 * annotating it with {@code @Repository} and removing the {@code @Repository}
 * annotation from {@link InMemoryUserRepository}.
 *
 * <p>Example entity mapping and {@code JpaRepository} delegate should be added here.
 */
public class JpaUserRepository implements UserRepository {

    // TODO: Inject a Spring Data JpaRepository<UserJpaEntity, UUID> delegate
    // TODO: Inject a UserMapper (MapStruct) to convert between domain and JPA entities

    @Override
    public User save(User user) {
        // TODO: map User -> UserJpaEntity, call delegate.save(), map back
        throw new UnsupportedOperationException("JPA adapter not yet implemented");
    }

    @Override
    public Optional<User> findById(UUID id) {
        // TODO: delegate.findById(id).map(mapper::toDomain)
        throw new UnsupportedOperationException("JPA adapter not yet implemented");
    }

    @Override
    public Optional<User> findByEmail(String email) {
        // TODO: delegate.findByEmail(email).map(mapper::toDomain)
        throw new UnsupportedOperationException("JPA adapter not yet implemented");
    }

    @Override
    public boolean existsByEmail(String email) {
        // TODO: delegate.existsByEmail(email)
        throw new UnsupportedOperationException("JPA adapter not yet implemented");
    }
}
