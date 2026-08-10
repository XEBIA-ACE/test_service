package com.ecommerce.platform.adapter.out.persistence.mongodb;

import com.ecommerce.platform.adapter.out.persistence.mongodb.CartDocument.CartItemDocument;
import com.ecommerce.platform.domain.model.Cart;
import com.ecommerce.platform.domain.model.CartItem;
import com.ecommerce.platform.domain.port.out.CartRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Outbound persistence adapter that implements {@link CartRepositoryPort} using
 * Spring Data MongoDB.
 *
 * <p>This class is responsible for:
 * <ul>
 *   <li>Mapping between the domain model {@link Cart} / {@link CartItem} and
 *       the MongoDB documents {@link CartDocument} / {@link CartItemDocument}.</li>
 *   <li>Delegating actual database operations to {@link CartMongoRepository}.</li>
 * </ul>
 *
 * <p>No business logic belongs here — only translation and delegation.
 */
@Component
@RequiredArgsConstructor
public class CartPersistenceAdapter implements CartRepositoryPort {

    private final CartMongoRepository cartMongoRepository;

    // -----------------------------------------------------------------------
    // CartRepositoryPort implementation
    // -----------------------------------------------------------------------

    @Override
    public Cart save(Cart cart) {
        CartDocument document = toDocument(cart);
        CartDocument saved = cartMongoRepository.save(document);
        return toDomain(saved);
    }

    @Override
    public Optional<Cart> findById(String id) {
        return cartMongoRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Cart> findByUserId(Long userId) {
        return cartMongoRepository.findByUserId(userId).map(this::toDomain);
    }

    @Override
    public void deleteById(String id) {
        cartMongoRepository.deleteById(id);
    }

    @Override
    public void deleteByUserId(Long userId) {
        cartMongoRepository.deleteByUserId(userId);
    }

    // -----------------------------------------------------------------------
    // Mapping helpers
    // -----------------------------------------------------------------------

    /**
     * Converts a domain {@link Cart} to a MongoDB {@link CartDocument}.
     *
     * @param cart the domain model; must not be {@code null}
     * @return the corresponding MongoDB document
     */
    private CartDocument toDocument(Cart cart) {
        List<CartItemDocument> itemDocs = cart.getItems().stream()
                .map(item -> CartItemDocument.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .build())
                .toList();

        return CartDocument.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(itemDocs)
                .build();
    }

    /**
     * Converts a MongoDB {@link CartDocument} to a domain {@link Cart}.
     *
     * @param document the MongoDB document; must not be {@code null}
     * @return the corresponding domain model
     */
    private Cart toDomain(CartDocument document) {
        List<CartItem> items = document.getItems().stream()
                .map(doc -> CartItem.builder()
                        .productId(doc.getProductId())
                        .productName(doc.getProductName())
                        .unitPrice(doc.getUnitPrice())
                        .quantity(doc.getQuantity())
                        .build())
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));

        LocalDateTime createdAt = document.getCreatedAt() != null
                ? LocalDateTime.ofInstant(document.getCreatedAt(), ZoneOffset.UTC)
                : LocalDateTime.now();
        LocalDateTime updatedAt = document.getUpdatedAt() != null
                ? LocalDateTime.ofInstant(document.getUpdatedAt(), ZoneOffset.UTC)
                : LocalDateTime.now();

        return Cart.builder()
                .id(document.getId())
                .userId(document.getUserId())
                .items(items)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }
}
