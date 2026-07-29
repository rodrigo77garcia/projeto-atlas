package com.atlas.domains.identity.application.usecase;

import com.atlas.domains.identity.application.service.RefreshTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogoutUseCase {
    private final RefreshTokenService refreshTokenService;
    public LogoutUseCase(RefreshTokenService refreshTokenService) { this.refreshTokenService = refreshTokenService; }
    @Transactional
    public void execute(String refreshToken) { refreshTokenService.revoke(refreshToken); }
}
