package com.atlas.domains.identity.api.controller;

import com.atlas.domains.identity.api.request.LoginRequest;
import com.atlas.domains.identity.api.request.UserRequest;
import com.atlas.domains.identity.api.request.RefreshTokenRequest;
import com.atlas.domains.identity.api.request.UpdateProfileRequest;
import com.atlas.domains.identity.api.response.LoginResponse;
import com.atlas.domains.identity.api.response.UserResponse;
import com.atlas.domains.identity.application.usecase.AuthenticateUserUseCase;
import com.atlas.domains.identity.application.usecase.GetCurrentUserUseCase;
import com.atlas.domains.identity.application.usecase.RegisterUserUseCase;
import com.atlas.domains.identity.application.usecase.RefreshSessionUseCase;
import com.atlas.domains.identity.application.usecase.LogoutUseCase;
import com.atlas.domains.identity.application.usecase.UpdateProfileUseCase;
import com.atlas.platform.security.AuthenticatedUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
    private final RefreshSessionUseCase refreshSessionUseCase;
    private final LogoutUseCase logoutUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;

    public AuthController(
            RegisterUserUseCase registerUserUseCase,
            AuthenticateUserUseCase authenticateUserUseCase,
            GetCurrentUserUseCase getCurrentUserUseCase,
            AuthenticatedUserProvider authenticatedUserProvider,
            RefreshSessionUseCase refreshSessionUseCase,
            LogoutUseCase logoutUseCase,
            UpdateProfileUseCase updateProfileUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.getCurrentUserUseCase = getCurrentUserUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.refreshSessionUseCase = refreshSessionUseCase;
        this.logoutUseCase = logoutUseCase;
        this.updateProfileUseCase = updateProfileUseCase;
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

    @PostMapping("/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return refreshSessionUseCase.execute(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        logoutUseCase.execute(request.refreshToken());
    }

    @GetMapping("/me")
    public UserResponse me() {
        return getCurrentUserUseCase.execute(authenticatedUserProvider.currentUserUuid().toString());
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return updateProfileUseCase.execute(authenticatedUserProvider.currentUserUuid(), request);
    }
}
