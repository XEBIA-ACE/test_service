package com.ecommerce.platform.domain.port.in;

import com.ecommerce.platform.domain.model.User;

/**
 * Inbound port (primary port) for the user-registration use case.
 *
 * <p>Any driving adapter (e.g. a REST controller or a CLI command) that wants
 * to register a new user must call this interface. The concrete implementation
 * lives in the domain service layer ({@code UserRegistrationService}).
 */
public interface UserRegistrationUseCase {

    /**
     * Registers a new user account using a command object.
     *
     * <p>The implementation is responsible for:
     * <ol>
     *   <li>Validating that the username and e-mail are not already taken.</li>
     *   <li>Encoding the raw password before persisting.</li>
     *   <li>Persisting the new {@link User} via the outbound repository port.</li>
     *   <li>Triggering an e-mail verification flow (e.g. sending a token).</li>
     * </ol>
     *
     * @param command encapsulates all data required to create the account
     * @return the newly created and persisted {@link User}
     * @throws com.ecommerce.platform.domain.exception.UserAlreadyExistsException
     *         if the username or e-mail is already registered
     */
    User registerUser(RegisterUserCommand command);

    /**
     * Convenience overload that wraps the three parameters into a
     * {@link RegisterUserCommand} and delegates to {@link #registerUser(RegisterUserCommand)}.
     *
     * @param username    desired username
     * @param rawPassword plain-text password
     * @param email       e-mail address
     * @return the newly created and persisted {@link User}
     */
    default User registerUser(String username, String rawPassword, String email) {
        return registerUser(new RegisterUserCommand(username, rawPassword, email));
    }

    /**
     * Confirms a user's e-mail address using the token that was sent during
     * registration. Looks up the user by the token itself.
     *
     * @param verificationToken the one-time token issued at registration time
     * @return the updated {@link User} with {@code emailVerified = true}
     * @throws com.ecommerce.platform.domain.exception.InvalidVerificationTokenException
     *         if the token is unknown or has already been used
     */
    User verifyEmail(String verificationToken);

    /**
     * Confirms a user's e-mail address using the user id and the token.
     *
     * @param userId            the identifier of the user whose e-mail is being verified
     * @param verificationToken the one-time token issued at registration time
     * @throws com.ecommerce.platform.domain.exception.UserNotFoundException
     *         if no user with the given id exists
     * @throws com.ecommerce.platform.domain.exception.InvalidVerificationTokenException
     *         if the token does not match or has expired
     */
    void verifyEmail(Long userId, String verificationToken);

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param userId the user's id
     * @return the {@link User}
     * @throws com.ecommerce.platform.domain.exception.UserNotFoundException
     *         if no user with the given id exists
     */
    User getUserById(Long userId);

    // -----------------------------------------------------------------------
    // Command record
    // -----------------------------------------------------------------------

    /**
     * Immutable value object carrying the data needed to register a user.
     *
     * @param username  desired username (must be unique)
     * @param rawPassword plain-text password (will be encoded by the service)
     * @param email     e-mail address (must be unique)
     */
    record RegisterUserCommand(String username, String rawPassword, String email) {

        public RegisterUserCommand {
            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException("Username must not be blank");
            }
            if (rawPassword == null || rawPassword.isBlank()) {
                throw new IllegalArgumentException("Password must not be blank");
            }
            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException("Email must not be blank");
            }
        }
    }
}
