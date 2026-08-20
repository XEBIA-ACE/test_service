package com.ecommerce.platform.domain.service;

import com.ecommerce.platform.domain.exception.CartNotFoundException;
import com.ecommerce.platform.domain.model.Cart;
import com.ecommerce.platform.domain.model.CartItem;
import com.ecommerce.platform.domain.port.in.CartManagementUseCase;
import com.ecommerce.platform.domain.port.out.CartRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain service that implements the {@link CartManagementUseCase}.
 *
 * <p>All cart mutation operations follow the same pattern:
 * <ol>
 *   <li>Load (or create) the cart for the given user.</li>
 *   <li>Apply the domain operation on the {@link Cart} aggregate.</li>
 *   <li>Persist the updated cart and return it.</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartManagementService implements CartManagementUseCase {

    private final CartRepositoryPort cartRepositoryPort;

    // -----------------------------------------------------------------------
    // CartManagementUseCase implementation
    // -----------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * <p>If the user does not yet have a cart a new one is created on the fly.
     * If the product is already in the cart its quantity is incremented.
     */
    @Override
    public Cart addItemToCart(AddItemCommand command) {
        log.info("Adding productId='{}' (qty={}) to cart for userId={}",
                command.productId(), command.quantity(), command.userId());

        Cart cart = cartRepositoryPort.findByUserId(command.userId())
                .orElseGet(() -> Cart.builder()
                        .userId(command.userId())
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build());

        CartItem newItem = CartItem.builder()
                .productId(command.productId())
                .productName(command.productName())
                .unitPrice(command.unitPrice())
                .quantity(command.quantity())
                .build();

        cart.addItem(newItem);
        cart.setUpdatedAt(LocalDateTime.now());
        Cart savedCart = cartRepositoryPort.save(cart);

        log.info("Cart updated for userId={}, total items={}, total={}",
                command.userId(), savedCart.getItems().size(), savedCart.calculateTotalPrice());

        return savedCart;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Convenience overload: delegates to {@link #addItemToCart(AddItemCommand)}.
     */
    @Override
    public Cart addItemToCart(Long userId, CartItem item) {
        log.info("Adding productId='{}' (qty={}) to cart for userId={}",
                item.getProductId(), item.getQuantity(), userId);

        Cart cart = cartRepositoryPort.findByUserId(userId)
                .orElseGet(() -> Cart.builder()
                        .userId(userId)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build());

        cart.addItem(item);
        cart.setUpdatedAt(LocalDateTime.now());
        Cart savedCart = cartRepositoryPort.save(cart);

        log.info("Cart updated for userId={}, total items={}, total={}",
                userId, savedCart.getItems().size(), savedCart.calculateTotalPrice());

        return savedCart;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Cart removeItemFromCart(Long userId, String productId) {
        log.info("Removing productId='{}' from cart for userId={}", productId, userId);

        Cart cart = cartRepositoryPort.findByUserId(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));

        cart.removeItem(productId);
        cart.setUpdatedAt(LocalDateTime.now());

        Cart savedCart = cartRepositoryPort.save(cart);

        log.info("Item removed. Cart for userId={} now has {} item(s)", userId,
                savedCart.getItems().size());

        return savedCart;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Cart updateItemQuantity(UpdateQuantityCommand command) {
        log.info("Updating quantity of productId='{}' to {} for userId={}",
                command.productId(), command.newQuantity(), command.userId());

        Cart cart = cartRepositoryPort.findByUserId(command.userId())
                .orElseThrow(() -> new CartNotFoundException(command.userId()));

        cart.updateItemQuantity(command.productId(), command.newQuantity());
        cart.setUpdatedAt(LocalDateTime.now());

        Cart savedCart = cartRepositoryPort.save(cart);

        log.info("Quantity updated for productId='{}' in cart for userId={}",
                command.productId(), command.userId());

        return savedCart;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Convenience overload: delegates to {@link #updateItemQuantity(UpdateQuantityCommand)}.
     */
    @Override
    public Cart updateItemQuantity(Long userId, String productId, int newQuantity) {
        return updateItemQuantity(new UpdateQuantityCommand(userId, productId, newQuantity));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Cart getCart(Long userId) {
        log.debug("Fetching cart for userId={}", userId);

        return cartRepositoryPort.findByUserId(userId)
                .orElseThrow(() -> new CartNotFoundException(userId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal calculateCartTotal(Long userId) {
        Cart cart = getCart(userId);
        BigDecimal total = cart.calculateTotalPrice();

        log.debug("Calculated total={} for userId={}", total, userId);

        return total;
    }
}
