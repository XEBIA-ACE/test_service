package com.example.usermanagement.application.service;

import com.example.usermanagement.application.port.in.RegisterUserUseCase;
import com.example.usermanagement.application.port.in.command.RegisterUserCommand;
import com.example.usermanagement.application.port.out.PasswordEncoder;
import com.example.usermanagement.application.port.out.UserRepository;
import com.example.usermanagement.domain.exception.UserAlreadyExistsException;
import com.example.usermanagement.domain.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service implementing the {@link RegisterUserUseCase}.
 */
@Service
@Transactional
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserService(UserRepository userRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(RegisterUserCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException(command.email());
        }

        String passwordHash = passwordEncoder.encode(command.rawPassword());
        User user = User.create(command.email(), passwordHash,
                command.firstName(), command.lastName());

        return userRepository.save(user);
    }
}
