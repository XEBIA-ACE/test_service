package com.ecommerce.platform.domain.service;

import com.ecommerce.platform.domain.exception.InvalidVerificationTokenException;
import com.ecommerce.platform.domain.exception.UserAlreadyExistsException;
import com.ecommerce.platform.domain.exception.UserNotFoundException;
import com.ecommerce.platform.domain.model.User;
import com.ecommerce.platform.domain.port.in.UserRegistrationUseCase;
import com.ecommerce.platform.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain service that implements the {@link UserRegistrationUseCase}.
 *
 * <p>This class contains the core business logic for registering users and
 * verifying their e-mail addresses. It depends only on domain interfaces
 * (ports) and is therefore fully decoupled from any infrastructure concern.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserRegistrationService implements UserRegistrationUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    // -----------------------------------------------------------------------
    // UserRegistrationUseCase implementation
    // -----------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * <p>Steps performed:
     * <ol>
     *   <li>Guard against duplicate username / e-mail.</li>
     *   <li>Encode the raw password with BCrypt.</li>
     *   <li>Generate a UUID-based e-mail verification token.</li>
     *   <li>Build and persist the {@link User} domain object.</li>
     * </ol>
     */
    @Override
    @Transactional
    public User registerUser(RegisterUserCommand command) {
        log.info("Registering new user with username='{}' and email='{}'",
                command.username(), command.email());

        if (userRepositoryPort.existsByUsername(command.username())) {
            throw new UserAlreadyExistsException(
                    "Username already taken: " + command.username());
        }

        if (userRepositoryPort.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException(
                    "Email already registered: " + command.email());
        }

        String encodedPassword = passwordEncoder.encode(command.rawPassword());
        String verificationToken = UUID.randomUUID().toString();

        User newUser = User.builder()
                .username(command.username())
                .passwordHash(encodedPassword)
                .email(command.email())
                .emailVerified(false)
                .verificationToken(verificationToken)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepositoryPort.save(newUser);

        log.info("User registered successfully with id={}", savedUser.getId());
        // In a real system an application event would be published here to
        // trigger the verification e-mail (e.g. via Spring ApplicationEventPublisher).

        return savedUser;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Looks up the user by the verification token, then marks the e-mail
     * as verified and clears the token.
     */
    @Override
    @Transactional
    public User verifyEmail(String verificationToken) {
        log.info("Verifying email by token");

        User user = userRepositoryPort.findByVerificationToken(verificationToken)
                .orElseThrow(() -> new InvalidVerificationTokenException(
                        "Invalid or expired verification token"));

        if (user.isEmailVerified()) {
            log.info("Email already verified for userId={}", user.getId());
            return user;
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setUpdatedAt(LocalDateTime.now());

        User saved = userRepositoryPort.save(user);
        log.info("Email verified successfully for userId={}", saved.getId());
        return saved;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Validates the token against the stored token for the given user id
     * and marks the e-mail as verified.
     */
    @Override
    @Transactional
    public void verifyEmail(Long userId, String verificationToken) {
        log.info("Verifying email for userId={}", userId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.isEmailVerified()) {
            log.info("Email already verified for userId={}", userId);
            return;
        }

        if (verificationToken == null
                || !verificationToken.equals(user.getVerificationToken())) {
            throw new InvalidVerificationTokenException(
                    "Invalid or expired verification token for userId: " + userId);
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setUpdatedAt(LocalDateTime.now());

        userRepositoryPort.save(user);

        log.info("Email verified successfully for userId={}", userId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepositoryPort.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
