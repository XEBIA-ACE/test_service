package com.ecommerce.platform.domain.model;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Domain model representing a customer's shopping cart.
 *
 * <p>A {@code Cart} is owned by exactly one user (identified by {@code userId})
 * and contains an ordered list of {@link CartItem} line items. All price
 * calculations are performed inside this aggregate root so that business rules
 * remain in the domain layer.
 */
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cart {

    /** Unique identifier of this cart (assigned by the persistence layer). */
    @EqualsAndHashCode.Include
    private String id;

    /** Identifier of the user who owns this cart. */
    private Long userId;

    /** Mutable list of line items. Initialised to an empty list by default. */
    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    /** Timestamp at which the cart was first created (UTC). */
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Timestamp of the most recent modification (UTC). */
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    // -----------------------------------------------------------------------
    // Domain behaviour
    // -----------------------------------------------------------------------

    /**
     * Returns an unmodifiable view of the cart's line items.
     *
     * @return immutable list of {@link CartItem}
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Adds a new item to the cart or increments the quantity of an existing
     * item with the same {@code productId}.
     *
     * @param item the item to add; must not be {@code null}
     */
    public void addItem(CartItem item) {
        if (item == null) {
            throw new IllegalArgumentException("CartItem must not be null");
        }
        Optional<CartItem> existing = findItemByProductId(item.getProductId());
        if (existing.isPresent()) {
            existing.get().updateQuantity(existing.get().getQuantity() + item.getQuantity());
        } else {
            items.add(item);
        }
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Removes the line item identified by {@code productId} from the cart.
     * If no such item exists the call is a no-op.
     *
     * @param productId the product identifier to remove
     */
    public void removeItem(String productId) {
        boolean removed = items.removeIf(i -> i.getProductId().equals(productId));
        if (removed) {
            this.updatedAt = LocalDateTime.now();
        }
    }

    /**
     * Updates the quantity of the line item identified by {@code productId}.
     *
     * @param productId   the product to update
     * @param newQuantity the desired quantity (must be &gt;= 1)
     * @throws java.util.NoSuchElementException if the product is not in the cart
     */
    public void updateItemQuantity(String productId, int newQuantity) {
        CartItem item = findItemByProductId(productId)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Product not found in cart: " + productId));
        item.updateQuantity(newQuantity);
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Calculates the total price of all items in the cart.
     *
     * <p>The result is rounded to two decimal places using
     * {@link RoundingMode#HALF_UP}.
     *
     * @return total price, never {@code null}
     */
    public BigDecimal calculateTotalPrice() {
        return items.stream()
                .map(CartItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns the number of distinct product lines in the cart.
     *
     * @return item count
     */
    public int itemCount() {
        return items.size();
    }

    /**
     * Returns {@code true} if the cart contains no items.
     *
     * @return {@code true} when empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------

    private Optional<CartItem> findItemByProductId(String productId) {
        return items.stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst();
    }
}
