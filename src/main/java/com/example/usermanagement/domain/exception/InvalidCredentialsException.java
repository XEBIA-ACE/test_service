package com.example.usermanagement.domain.exception;

/**
 * Thrown when authentication credentials are invalid.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid e-mail or password.");
    }
}
