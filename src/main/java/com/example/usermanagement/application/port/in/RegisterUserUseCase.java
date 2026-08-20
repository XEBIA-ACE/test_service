package com.example.usermanagement.application.port.in;

import com.example.usermanagement.application.port.in.command.RegisterUserCommand;
import com.example.usermanagement.domain.model.User;

/**
 * Inbound port — user registration use case.
 */
public interface RegisterUserUseCase {

    /**
     * Registers a new user.
     *
     * @param command validated registration data
     * @return the newly created {@link User}
     */
    User registerUser(RegisterUserCommand command);
}
