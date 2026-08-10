package com.ecommerce.platform.adapter.out.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data MongoDB repository for {@link CartDocument}.
 *
 * <p>This interface is an infrastructure concern and must <em>not</em> be
 * injected directly into domain services. Domain services depend on the
 * {@link com.ecommerce.platform.domain.port.out.CartRepositoryPort} outbound
 * port; the {@link CartPersistenceAdapter} bridges the two.
 */
@Repository
public interface CartMongoRepository extends MongoRepository<CartDocument, String> {

    /**
     * Finds the cart document owned by the given user.
     *
     * @param userId the owner's identifier
     * @return an {@link Optional} containing the document, or empty if not found
     */
    Optional<CartDocument> findByUserId(Long userId);

    /**
     * Deletes the cart document owned by the given user.
     * If no document exists for that user the call is a no-op.
     *
     * @param userId the owner's identifier
     */
    void deleteByUserId(Long userId);

    /**
     * Checks whether a cart document exists for the given user.
     *
     * @param userId the owner's identifier
     * @return {@code true} if a cart exists for that user
     */
    boolean existsByUserId(Long userId);
}
