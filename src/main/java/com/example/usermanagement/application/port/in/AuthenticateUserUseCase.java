package com.example.usermanagement.application.port.in;

import com.example.usermanagement.application.port.in.command.AuthenticateUserCommand;

/**
 * Inbound port — user authentication use case.
 */
public interface AuthenticateUserUseCase {

    /**
     * Authenticates a user and returns a signed JWT access token.
     *
     * @param command credentials
     * @return signed JWT string
     */
    String authenticate(AuthenticateUserCommand command);
}
