package com.ecommerce.platform.adapter.in.web;

import com.ecommerce.platform.adapter.in.web.dto.CartItemRequest;
import com.ecommerce.platform.domain.model.Cart;
import com.ecommerce.platform.domain.port.in.CartManagementUseCase;
import com.ecommerce.platform.domain.port.in.CartManagementUseCase.AddItemCommand;
import com.ecommerce.platform.domain.port.in.CartManagementUseCase.UpdateQuantityCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * REST adapter (inbound) for shopping-cart operations.
 *
 * <p>All endpoints delegate to {@link CartManagementUseCase}; no business
 * logic is implemented here.
 *
 * <ul>
 *   <li>{@code POST   /api/v1/cart/items}                  – add an item</li>
 *   <li>{@code DELETE /api/v1/cart/items/{productId}}       – remove an item</li>
 *   <li>{@code PUT    /api/v1/cart/items/{productId}}       – update quantity</li>
 *   <li>{@code GET    /api/v1/cart/{userId}}                – retrieve cart</li>
 * </ul>
 */
@Slf4j
@Validated
@RestController
@RequestMapping(value = "/api/v1/cart", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class CartController {

    private final CartManagementUseCase cartManagementUseCase;

    // -----------------------------------------------------------------------
    // POST /api/v1/cart/items
    // -----------------------------------------------------------------------

    /**
     * Adds a product to the user's shopping cart.
     *
     * <p>If the user does not yet have a cart one is created automatically.
     * If the product is already in the cart its quantity is incremented.
     *
     * @param request validated cart-item payload
     * @return {@code 201 Created} with the updated {@link Cart}
     */
    @PostMapping(value = "/items", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Cart> addItem(@Valid @RequestBody CartItemRequest request) {
        log.info("Adding productId='{}' to cart for userId={}",
                request.productId(), request.userId());

        AddItemCommand command = new AddItemCommand(
                request.userId(),
                request.productId(),
                request.productName(),
                request.unitPrice(),
                request.quantity()
        );

        Cart updatedCart = cartManagementUseCase.addItemToCart(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedCart);
    }

    // -----------------------------------------------------------------------
    // DELETE /api/v1/cart/items/{productId}
    // -----------------------------------------------------------------------

    /**
     * Removes a product from the user's shopping cart.
     *
     * @param productId the product to remove
     * @param userId    the cart owner (passed as a query parameter)
     * @return {@code 200 OK} with the updated {@link Cart}
     */
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Cart> removeItem(
            @PathVariable @NotBlank String productId,
            @RequestParam @NotNull Long userId) {

        log.info("Removing productId='{}' from cart for userId={}", productId, userId);

        Cart updatedCart = cartManagementUseCase.removeItemFromCart(userId, productId);
        return ResponseEntity.ok(updatedCart);
    }

    // -----------------------------------------------------------------------
    // PUT /api/v1/cart/items/{productId}
    // -----------------------------------------------------------------------

    /**
     * Updates the quantity of an existing cart item.
     *
     * @param productId   the product whose quantity should be updated
     * @param userId      the cart owner (passed as a query parameter)
     * @param newQuantity the desired quantity; must be at least 1
     * @return {@code 200 OK} with the updated {@link Cart}
     */
    @PutMapping("/items/{productId}")
    public ResponseEntity<Cart> updateItemQuantity(
            @PathVariable @NotBlank String productId,
            @RequestParam @NotNull Long userId,
            @RequestParam @Min(1) int newQuantity) {

        log.info("Updating quantity of productId='{}' to {} for userId={}",
                productId, newQuantity, userId);

        UpdateQuantityCommand command = new UpdateQuantityCommand(userId, productId, newQuantity);
        Cart updatedCart = cartManagementUseCase.updateItemQuantity(command);
        return ResponseEntity.ok(updatedCart);
    }

    // -----------------------------------------------------------------------
    // GET /api/v1/cart/{userId}
    // -----------------------------------------------------------------------

    /**
     * Retrieves the shopping cart for the given user, including the calculated
     * total price.
     *
     * @param userId the cart owner
     * @return {@code 200 OK} with the {@link Cart} and a {@code total} field
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getCart(@PathVariable @NotNull Long userId) {
        log.debug("Fetching cart for userId={}", userId);

        Cart cart = cartManagementUseCase.getCart(userId);
        BigDecimal total = cartManagementUseCase.calculateCartTotal(userId);

        Map<String, Object> response = Map.of(
                "cart", cart,
                "total", total
        );

        return ResponseEntity.ok(response);
    }
}
