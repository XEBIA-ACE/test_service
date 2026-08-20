package com.ecommerce.platform.adapter.in.web;

import com.ecommerce.platform.adapter.in.web.dto.RegisterUserRequest;
import com.ecommerce.platform.domain.model.User;
import com.ecommerce.platform.domain.port.in.UserRegistrationUseCase;
import com.ecommerce.platform.domain.port.in.UserRegistrationUseCase.RegisterUserCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST adapter (inbound) for user-related operations.
 *
 * <p>Translates HTTP requests into {@link UserRegistrationUseCase} calls and
 * maps domain results back to HTTP responses. No business logic lives here.
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UserController {

    private final UserRegistrationUseCase userRegistrationUseCase;

    // -----------------------------------------------------------------------
    // POST /api/v1/users/register
    // -----------------------------------------------------------------------

    /**
     * Registers a new user account.
     *
     * <p>The request body is validated via Bean Validation before the use case
     * is invoked. On success the response contains the newly created user's
     * {@code id}, {@code username}, and {@code email} together with a message
     * instructing the client to verify their e-mail address.
     *
     * @param request validated registration payload
     * @return {@code 201 Created} with a JSON body on success
     */
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> registerUser(
            @Valid @RequestBody RegisterUserRequest request) {

        log.info("Received registration request for username='{}'", request.username());

        RegisterUserCommand command = new RegisterUserCommand(
                request.username(),
                request.password(),
                request.email()
        );

        User createdUser = userRegistrationUseCase.registerUser(command);

        Map<String, Object> responseBody = Map.of(
                "id", createdUser.getId(),
                "username", createdUser.getUsername(),
                "email", createdUser.getEmail(),
                "emailVerified", createdUser.isEmailVerified(),
                "message", "Registration successful. Please verify your email address."
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
    }
}
