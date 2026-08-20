package com.example.usermanagement.adapter.in.web;

import com.example.usermanagement.adapter.in.web.dto.AuthRequest;
import com.example.usermanagement.adapter.in.web.dto.AuthResponse;
import com.example.usermanagement.adapter.in.web.dto.RegisterRequest;
import com.example.usermanagement.adapter.in.web.dto.UserResponse;
import com.example.usermanagement.application.port.in.AuthenticateUserUseCase;
import com.example.usermanagement.application.port.in.RegisterUserUseCase;
import com.example.usermanagement.application.port.in.command.AuthenticateUserCommand;
import com.example.usermanagement.application.port.in.command.RegisterUserCommand;
import com.example.usermanagement.domain.model.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Inbound REST adapter — user registration and authentication endpoints.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;

    public UserController(RegisterUserUseCase registerUserUseCase,
                          AuthenticateUserUseCase authenticateUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
    }

    /**
     * POST /api/v1/users/register — registers a new user.
     *
     * @param request validated registration payload
     * @return 201 Created with the new user representation
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterUserCommand command = new RegisterUserCommand(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName()
        );
        User user = registerUserUseCase.registerUser(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user));
    }

    /**
     * POST /api/v1/users/login — authenticates a user and returns a JWT.
     *
     * @param request credentials payload
     * @return 200 OK with a signed JWT access token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        AuthenticateUserCommand command = new AuthenticateUserCommand(
                request.email(),
                request.password()
        );
        String token = authenticateUserUseCase.authenticate(command);
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
