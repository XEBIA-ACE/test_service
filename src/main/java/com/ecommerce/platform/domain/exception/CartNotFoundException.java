package com.ecommerce.platform.domain.exception;

/**
 * Thrown when a shopping cart cannot be found for the requested user or cart id.
 */
public class CartNotFoundException extends RuntimeException {

    public CartNotFoundException(String message) {
        super(message);
    }

    public CartNotFoundException(Long userId) {
        super("Cart not found for userId: " + userId);
    }

    public CartNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
