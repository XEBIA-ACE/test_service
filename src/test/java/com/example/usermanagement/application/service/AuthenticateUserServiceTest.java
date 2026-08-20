package com.example.usermanagement.application.service;

import com.example.usermanagement.application.port.in.command.AuthenticateUserCommand;
import com.example.usermanagement.application.port.out.PasswordEncoder;
import com.example.usermanagement.application.port.out.TokenProvider;
import com.example.usermanagement.application.port.out.UserRepository;
import com.example.usermanagement.domain.exception.InvalidCredentialsException;
import com.example.usermanagement.domain.model.User;
import com.example.usermanagement.domain.model.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthenticateUserService}.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticateUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenProvider tokenProvider;

    @InjectMocks
    private AuthenticateUserService authenticateUserService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = new User(
                UUID.randomUUID(),
                "alice@example.com",
                "$2a$hashed",
                "Alice",
                "Smith",
                UserStatus.ACTIVE,
                Instant.now(),
                Instant.now()
        );
    }

    @Test
    @DisplayName("authenticate — valid credentials return a JWT token")
    void authenticate_validCredentials_returnsToken() {
        when(userRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("s3cur3P@ss", "$2a$hashed")).thenReturn(true);
        when(tokenProvider.generateToken(activeUser)).thenReturn("signed.jwt.token");

        String token = authenticateUserService.authenticate(
                new AuthenticateUserCommand("alice@example.com", "s3cur3P@ss"));

        assertThat(token).isEqualTo("signed.jwt.token");
        verify(tokenProvider).generateToken(activeUser);
    }

    @Test
    @DisplayName("authenticate — unknown email throws InvalidCredentialsException")
    void authenticate_unknownEmail_throwsException() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticateUserService.authenticate(
                new AuthenticateUserCommand("unknown@example.com", "any")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    @DisplayName("authenticate — wrong password throws InvalidCredentialsException")
    void authenticate_wrongPassword_throwsException() {
        when(userRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrongPass", "$2a$hashed")).thenReturn(false);

        assertThatThrownBy(() -> authenticateUserService.authenticate(
                new AuthenticateUserCommand("alice@example.com", "wrongPass")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    @DisplayName("authenticate — inactive user throws InvalidCredentialsException")
    void authenticate_inactiveUser_throwsException() {
        User inactiveUser = new User(
                UUID.randomUUID(),
                "alice@example.com",
                "$2a$hashed",
                "Alice",
                "Smith",
                UserStatus.INACTIVE,
                Instant.now(),
                Instant.now()
        );
        when(userRepository.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(inactiveUser));

        assertThatThrownBy(() -> authenticateUserService.authenticate(
                new AuthenticateUserCommand("alice@example.com", "s3cur3P@ss")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenProvider, never()).generateToken(any());
    }
}
