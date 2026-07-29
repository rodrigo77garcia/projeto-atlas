package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.api.response.LoginResponse;
import com.atlas.domains.identity.application.service.RefreshTokenService;
import com.atlas.domains.identity.domain.entity.RefreshToken;
import com.atlas.domains.identity.domain.entity.User;
import com.atlas.domains.identity.domain.repository.UserRepository;
import com.atlas.domains.identity.infrastructure.security.JwtService;
import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshSessionUseCase {
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    public RefreshSessionUseCase(RefreshTokenService refreshTokenService,
            UserRepository userRepository, JwtService jwtService) {
        this.refreshTokenService = refreshTokenService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }
    @Transactional
    public LoginResponse execute(String rawToken) {
        RefreshToken current = refreshTokenService.requireUsable(rawToken);
        User user = userRepository.findByUuid(current.getUserUuid()).filter(value -> Boolean.TRUE.equals(value.getEnabled()))
            .orElseThrow(() -> new BusinessException(ErrorCode.IDENTITY_003, HttpStatus.UNAUTHORIZED,
                "User is unavailable."));
        String replacement = refreshTokenService.rotate(current).rawToken();
        return new LoginResponse(jwtService.generateAccessToken(user), replacement, "Bearer",
            jwtService.accessTokenExpirationSeconds());
    }
}
