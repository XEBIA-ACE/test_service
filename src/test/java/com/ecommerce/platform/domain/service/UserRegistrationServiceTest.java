package com.ecommerce.platform.domain.service;

import com.ecommerce.platform.domain.exception.InvalidVerificationTokenException;
import com.ecommerce.platform.domain.exception.UserAlreadyExistsException;
import com.ecommerce.platform.domain.exception.UserNotFoundException;
import com.ecommerce.platform.domain.model.User;
import com.ecommerce.platform.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserRegistrationService}.
 *
 * <p>All dependencies are mocked with Mockito so that these tests run without
 * any Spring context or database connections.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserRegistrationService")
class UserRegistrationServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserRegistrationService userRegistrationService;

    // -----------------------------------------------------------------------
    // registerUser
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("registerUser")
    class RegisterUser {

        @BeforeEach
        void setUp() {
            when(userRepositoryPort.existsByUsername(anyString())).thenReturn(false);
            when(userRepositoryPort.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("hashed-password");
            when(userRepositoryPort.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                return User.builder()
                        .id(1L)
                        .username(u.getUsername())
                        .passwordHash(u.getPasswordHash())
                        .email(u.getEmail())
                        .emailVerified(u.isEmailVerified())
                        .verificationToken(u.getVerificationToken())
                        .createdAt(u.getCreatedAt())
                        .updatedAt(u.getUpdatedAt())
                        .build();
            });
        }

        @Test
        @DisplayName("successfully registers a new user with hashed password")
        void validInput_registersUserWithHashedPassword() {
            User result = userRegistrationService.registerUser("alice", "plaintext", "alice@example.com");

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getUsername()).isEqualTo("alice");
            assertThat(result.getEmail()).isEqualTo("alice@example.com");
            assertThat(result.getPasswordHash()).isEqualTo("hashed-password");
            assertThat(result.isEmailVerified()).isFalse();
            assertThat(result.getVerificationToken()).isNotBlank();
        }

        @Test
        @DisplayName("persists user via repository")
        void validInput_callsSaveOnRepository() {
            userRegistrationService.registerUser("alice", "plaintext", "alice@example.com");

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userRepositoryPort).save(captor.capture());

            User saved = captor.getValue();
            assertThat(saved.getUsername()).isEqualTo("alice");
            assertThat(saved.getEmail()).isEqualTo("alice@example.com");
        }

        @Test
        @DisplayName("throws UserAlreadyExistsException when username is taken")
        void duplicateUsername_throwsUserAlreadyExistsException() {
            when(userRepositoryPort.existsByUsername("alice")).thenReturn(true);

            assertThatThrownBy(() ->
                    userRegistrationService.registerUser("alice", "plaintext", "alice@example.com"))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessageContaining("alice");

            verify(userRepositoryPort, never()).save(any());
        }

        @Test
        @DisplayName("throws UserAlreadyExistsException when email is taken")
        void duplicateEmail_throwsUserAlreadyExistsException() {
            when(userRepositoryPort.existsByEmail("alice@example.com")).thenReturn(true);

            assertThatThrownBy(() ->
                    userRegistrationService.registerUser("alice", "plaintext", "alice@example.com"))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessageContaining("alice@example.com");

            verify(userRepositoryPort, never()).save(any());
        }

        @Test
        @DisplayName("generates a non-null verification token for new user")
        void newUser_hasVerificationToken() {
            User result = userRegistrationService.registerUser("bob", "password1", "bob@example.com");

            assertThat(result.getVerificationToken()).isNotNull().isNotBlank();
        }

        @Test
        @DisplayName("new user is not email-verified by default")
        void newUser_isNotEmailVerified() {
            User result = userRegistrationService.registerUser("carol", "password1", "carol@example.com");

            assertThat(result.isEmailVerified()).isFalse();
        }
    }

    // -----------------------------------------------------------------------
    // verifyEmail
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("verifyEmail")
    class VerifyEmail {

        @Test
        @DisplayName("marks user as email-verified when token matches")
        void validToken_marksUserAsVerified() {
            User unverified = User.builder()
                    .id(1L)
                    .username("alice")
                    .email("alice@example.com")
                    .passwordHash("hash")
                    .emailVerified(false)
                    .verificationToken("valid-token-123")
                    .build();

            when(userRepositoryPort.findByVerificationToken("valid-token-123"))
                    .thenReturn(Optional.of(unverified));
            when(userRepositoryPort.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            User result = userRegistrationService.verifyEmail("valid-token-123");

            assertThat(result.isEmailVerified()).isTrue();
            assertThat(result.getVerificationToken()).isNull();
        }

        @Test
        @DisplayName("throws InvalidVerificationTokenException for unknown token")
        void unknownToken_throwsInvalidVerificationTokenException() {
            when(userRepositoryPort.findByVerificationToken("bad-token"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> userRegistrationService.verifyEmail("bad-token"))
                    .isInstanceOf(InvalidVerificationTokenException.class);
        }
    }

    // -----------------------------------------------------------------------
    // getUserById
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getUserById")
    class GetUserById {

        @Test
        @DisplayName("returns user when found")
        void existingId_returnsUser() {
            User user = User.builder().id(1L).username("alice").email("alice@example.com").build();
            when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));

            User result = userRegistrationService.getUserById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getUsername()).isEqualTo("alice");
        }

        @Test
        @DisplayName("throws UserNotFoundException when user does not exist")
        void unknownId_throwsUserNotFoundException() {
            when(userRepositoryPort.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userRegistrationService.getUserById(99L))
                    .isInstanceOf(UserNotFoundException.class);
        }
    }
}
