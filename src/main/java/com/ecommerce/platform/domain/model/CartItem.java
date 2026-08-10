package com.ecommerce.platform.domain.model;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Domain model representing a single line item inside a shopping cart.
 *
 * <p>A {@code CartItem} is identified by its {@code productId} and holds the
 * quantity the customer wishes to purchase together with the unit price at the
 * time the item was added to the cart.
 */
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CartItem {

    /** Identifier of the product being purchased. */
    @EqualsAndHashCode.Include
    private String productId;

    /** Human-readable product name (snapshot at add-to-cart time). */
    private String productName;

    /**
     * Unit price of the product at the time it was added to the cart.
     * Stored as a snapshot so that subsequent price changes do not silently
     * alter the customer's cart total.
     */
    private BigDecimal unitPrice;

    /** Number of units the customer wants to purchase. Must be &gt;= 1. */
    private int quantity;

    // -----------------------------------------------------------------------
    // Domain behaviour
    // -----------------------------------------------------------------------

    /**
     * Updates the quantity of this line item.
     *
     * @param newQuantity the desired quantity; must be at least 1
     * @throws IllegalArgumentException if {@code newQuantity} is less than 1
     */
    public void updateQuantity(int newQuantity) {
        if (newQuantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1, but was: " + newQuantity);
        }
        this.quantity = newQuantity;
    }

    /**
     * Calculates the subtotal for this line item.
     *
     * @return {@code unitPrice × quantity}
     */
    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
