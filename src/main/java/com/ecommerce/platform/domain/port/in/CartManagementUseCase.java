package com.ecommerce.platform.domain.port.in;

import com.ecommerce.platform.domain.model.Cart;

import java.math.BigDecimal;

/**
 * Inbound port (primary port) for all shopping-cart management operations.
 *
 * <p>Driving adapters (REST controllers, message consumers, etc.) interact with
 * the cart exclusively through this interface. The concrete implementation lives
 * in {@code CartManagementService}.
 */
public interface CartManagementUseCase {

    /**
     * Adds a product to the user's cart. If the product is already present its
     * quantity is incremented by the amount specified in the command.
     *
     * @param command encapsulates the user, product, and quantity information
     * @return the updated {@link Cart}
     * @throws com.ecommerce.platform.domain.exception.UserNotFoundException
     *         if no user with the given id exists
     */
    Cart addItemToCart(AddItemCommand command);

    /**
     * Convenience overload: adds a {@link com.ecommerce.platform.domain.model.CartItem}
     * directly to the user's cart.
     *
     * @param userId the cart owner
     * @param item   the item to add
     * @return the updated {@link Cart}
     */
    Cart addItemToCart(Long userId, com.ecommerce.platform.domain.model.CartItem item);

    /**
     * Removes a product line entirely from the user's cart.
     *
     * @param userId    the owner of the cart
     * @param productId the product to remove
     * @return the updated {@link Cart}
     * @throws com.ecommerce.platform.domain.exception.CartNotFoundException
     *         if the user does not have an active cart
     */
    Cart removeItemFromCart(Long userId, String productId);

    /**
     * Sets the quantity of an existing cart line item to the specified value.
     *
     * @param command encapsulates the user, product, and new quantity
     * @return the updated {@link Cart}
     * @throws com.ecommerce.platform.domain.exception.CartNotFoundException
     *         if the user does not have an active cart
     * @throws java.util.NoSuchElementException
     *         if the product is not present in the cart
     */
    Cart updateItemQuantity(UpdateQuantityCommand command);

    /**
     * Convenience overload: updates the quantity of an existing cart line item.
     *
     * @param userId      the cart owner
     * @param productId   the product whose quantity should be updated
     * @param newQuantity the desired quantity (must be &gt;= 1)
     * @return the updated {@link Cart}
     * @throws com.ecommerce.platform.domain.exception.CartNotFoundException
     *         if the user does not have an active cart
     */
    Cart updateItemQuantity(Long userId, String productId, int newQuantity);

    /**
     * Retrieves the current cart for the given user.
     *
     * @param userId the owner of the cart
     * @return the user's {@link Cart}
     * @throws com.ecommerce.platform.domain.exception.CartNotFoundException
     *         if the user does not have an active cart
     */
    Cart getCart(Long userId);

    /**
     * Calculates and returns the total price of all items in the user's cart.
     *
     * @param userId the owner of the cart
     * @return total price rounded to two decimal places
     * @throws com.ecommerce.platform.domain.exception.CartNotFoundException
     *         if the user does not have an active cart
     */
    BigDecimal calculateCartTotal(Long userId);

    // -----------------------------------------------------------------------
    // Command records
    // -----------------------------------------------------------------------

    /**
     * Command for adding an item to a cart.
     *
     * @param userId      the cart owner
     * @param productId   the product to add
     * @param productName human-readable product name (snapshot)
     * @param unitPrice   price per unit at the time of adding
     * @param quantity    number of units to add (must be &gt;= 1)
     */
    record AddItemCommand(
            Long userId,
            String productId,
            String productName,
            java.math.BigDecimal unitPrice,
            int quantity) {

        public AddItemCommand {
            if (userId == null) {
                throw new IllegalArgumentException("userId must not be null");
            }
            if (productId == null || productId.isBlank()) {
                throw new IllegalArgumentException("productId must not be blank");
            }
            if (unitPrice == null || unitPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("unitPrice must be non-negative");
            }
            if (quantity < 1) {
                throw new IllegalArgumentException("quantity must be at least 1");
            }
        }
    }

    /**
     * Command for updating the quantity of an existing cart line item.
     *
     * @param userId      the cart owner
     * @param productId   the product whose quantity should be updated
     * @param newQuantity the desired quantity (must be &gt;= 1)
     */
    record UpdateQuantityCommand(Long userId, String productId, int newQuantity) {

        public UpdateQuantityCommand {
            if (userId == null) {
                throw new IllegalArgumentException("userId must not be null");
            }
            if (productId == null || productId.isBlank()) {
                throw new IllegalArgumentException("productId must not be blank");
            }
            if (newQuantity < 1) {
                throw new IllegalArgumentException("newQuantity must be at least 1");
            }
        }
    }
}
