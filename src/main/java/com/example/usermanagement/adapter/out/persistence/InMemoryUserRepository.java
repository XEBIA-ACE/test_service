package com.example.usermanagement.adapter.out.persistence;

import com.example.usermanagement.application.port.out.UserRepository;
import com.example.usermanagement.domain.model.User;
import com.example.usermanagement.domain.model.UserStatus;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory outbound adapter implementing {@link UserRepository}.
 *
 * <p>Suitable for development and testing. Replace with a JPA adapter for
 * production use.
 *
 * @see JpaUserRepository for the production JPA-backed implementation
 */
@Repository
public class InMemoryUserRepository implements UserRepository {

    private final Map<UUID, User> store = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        store.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return store.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public boolean existsByEmail(String email) {
        return store.values().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }
}
