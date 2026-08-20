package com.example.usermanagement.application.service;

import com.example.usermanagement.application.port.in.AuthenticateUserUseCase;
import com.example.usermanagement.application.port.in.command.AuthenticateUserCommand;
import com.example.usermanagement.application.port.out.PasswordEncoder;
import com.example.usermanagement.application.port.out.TokenProvider;
import com.example.usermanagement.application.port.out.UserRepository;
import com.example.usermanagement.domain.exception.InvalidCredentialsException;
import com.example.usermanagement.domain.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service implementing the {@link AuthenticateUserUseCase}.
 */
@Service
@Transactional(readOnly = true)
public class AuthenticateUserService implements AuthenticateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    public AuthenticateUserService(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder,
                                   TokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public String authenticate(AuthenticateUserCommand command) {
        User user = userRepository.findByEmail(command.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isActive()) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(command.rawPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return tokenProvider.generateToken(user);
    }
}
