package com.ecommerce.platform.domain.exception;

/**
 * Thrown when an e-mail verification token is invalid, does not match the
 * stored token, or has already been used.
 */
public class InvalidVerificationTokenException extends RuntimeException {

    public InvalidVerificationTokenException(String message) {
        super(message);
    }

    public InvalidVerificationTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
