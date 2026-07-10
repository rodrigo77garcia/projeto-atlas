package com.atlas.domains.identity.api.controller;

import com.atlas.domains.identity.api.request.LoginRequest;
import com.atlas.domains.identity.api.request.UserRequest;
import com.atlas.domains.identity.api.response.LoginResponse;
import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.usecase.AuthenticateUserUseCase;
import com.atlas.domains.identity.application.usecase.GetCurrentUserUseCase;
import com.atlas.domains.identity.application.usecase.RegisterUserUseCase;
import com.atlas.platform.security.AuthenticatedUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public AuthController(
            RegisterUserUseCase registerUserUseCase,
            AuthenticateUserUseCase authenticateUserUseCase,
            GetCurrentUserUseCase getCurrentUserUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.getCurrentUserUseCase = getCurrentUserUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody UserRequest request) {
        return registerUserUseCase.execute(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authenticateUserUseCase.execute(request);
    }

    @GetMapping("/me")
    public UserResponse me() {
        return getCurrentUserUseCase.execute(authenticatedUserProvider.currentUserUuid().toString());
    }
}
