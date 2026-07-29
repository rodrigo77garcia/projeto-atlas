package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.request.LoginRequest;
import com.atlas.domains.identity.api.response.LoginResponse;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.port.PasswordHasher;
import com.atlas.domains.identity.domain.repository.UserRepository;
import com.atlas.domains.identity.infrastructure.security.JwtService;
import com.atlas.domains.identity.application.service.RefreshTokenService;
import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticateUserUseCase {

    private static final String TOKEN_TYPE = "Bearer";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticateUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public LoginResponse execute(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.IDENTITY_002,
                        HttpStatus.NOT_FOUND,
                        "User was not found."));

        if (!passwordHasher.matches(request.password(), user.getPassword())) {
            throw new BusinessException(
                    ErrorCode.IDENTITY_003,
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password.");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.issue(user.getUuid()).rawToken();
        return new LoginResponse(accessToken, refreshToken, TOKEN_TYPE,
                jwtService.accessTokenExpirationSeconds());
    }
}
