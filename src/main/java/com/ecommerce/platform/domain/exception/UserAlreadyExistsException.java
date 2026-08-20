package com.ecommerce.platform.domain.exception;

/**
 * Thrown when an attempt is made to register a user whose username or e-mail
 * address is already associated with an existing account.
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }

    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
