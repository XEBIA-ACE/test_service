package com.ecommerce.platform.domain.port.out;

import com.ecommerce.platform.domain.model.Cart;

import java.util.Optional;

/**
 * Outbound port (secondary port) for cart persistence operations.
 *
 * <p>The domain layer depends on this interface; the concrete implementation
 * lives in the persistence adapter layer (e.g. {@code CartPersistenceAdapter}
 * backed by Spring Data MongoDB).
 *
 * <p>All methods operate on the domain model {@link Cart} — never on MongoDB
 * documents or any other infrastructure type.
 */
public interface CartRepositoryPort {

    /**
     * Persists a new cart or replaces an existing one.
     *
     * @param cart the domain cart to save; must not be {@code null}
     * @return the saved cart, potentially with an assigned {@code id}
     */
    Cart save(Cart cart);

    /**
     * Looks up a cart by its unique identifier.
     *
     * @param id the cart's document id
     * @return an {@link Optional} containing the cart, or empty if not found
     */
    Optional<Cart> findById(String id);

    /**
     * Looks up the active cart for the given user.
     *
     * <p>Each user is expected to have at most one active cart at any time.
     *
     * @param userId the owner's identifier
     * @return an {@link Optional} containing the cart, or empty if the user
     *         has no active cart
     */
    Optional<Cart> findByUserId(Long userId);

    /**
     * Deletes the cart identified by {@code id}.
     * If no cart with that id exists the call is a no-op.
     *
     * @param id the cart's document id
     */
    void deleteById(String id);

    /**
     * Deletes the active cart owned by the given user.
     * If the user has no cart the call is a no-op.
     *
     * @param userId the owner's identifier
     */
    void deleteByUserId(Long userId);
}
