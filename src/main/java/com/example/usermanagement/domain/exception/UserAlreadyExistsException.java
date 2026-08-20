package com.example.usermanagement.domain.exception;

/**
 * Thrown when a user with the given e-mail already exists.
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String email) {
        super("A user with e-mail '" + email + "' already exists.");
    }
}
