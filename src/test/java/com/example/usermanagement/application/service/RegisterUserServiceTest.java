package com.example.usermanagement.application.service;

import com.example.usermanagement.application.port.in.command.RegisterUserCommand;
import com.example.usermanagement.application.port.out.PasswordEncoder;
import com.example.usermanagement.application.port.out.UserRepository;
import com.example.usermanagement.domain.exception.UserAlreadyExistsException;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link RegisterUserService}.
 */
@ExtendWith(MockitoExtension.class)
class RegisterUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegisterUserService registerUserService;

    private RegisterUserCommand validCommand;

    @BeforeEach
    void setUp() {
        validCommand = new RegisterUserCommand(
                "alice@example.com",
                "s3cur3P@ss",
                "Alice",
                "Smith"
        );
    }

    @Test
    @DisplayName("registerUser — happy path creates and returns a new user")
    void registerUser_happyPath_returnsNewUser() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("s3cur3P@ss")).thenReturn("$2a$hashed");

        User savedUser = new User(
                UUID.randomUUID(),
                "alice@example.com",
                "$2a$hashed",
                "Alice",
                "Smith",
                UserStatus.ACTIVE,
                Instant.now(),
                Instant.now()
        );
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = registerUserService.registerUser(validCommand);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        assertThat(result.getFirstName()).isEqualTo("Alice");
        assertThat(result.getStatus()).isEqualTo(UserStatus.ACTIVE);

        verify(userRepository).existsByEmail("alice@example.com");
        verify(passwordEncoder).encode("s3cur3P@ss");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("registerUser — duplicate email throws UserAlreadyExistsException")
    void registerUser_duplicateEmail_throwsException() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> registerUserService.registerUser(validCommand))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("alice@example.com");

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}
