package com.atlas.domains.identity.application.service;

import com.atlas.domains.identity.domain.entity.RefreshToken;
import com.atlas.domains.identity.domain.repository.RefreshTokenRepository;
import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenService {
    private static final Duration LIFETIME = Duration.ofDays(30);
    private final RefreshTokenRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();
    public RefreshTokenService(RefreshTokenRepository repository) { this.repository = repository; }

    public IssuedRefreshToken issue(UUID userUuid) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant now = Instant.now();
        RefreshToken token = new RefreshToken();
        token.setUuid(UUID.randomUUID()); token.setUserUuid(userUuid); token.setTokenHash(hash(raw));
        token.setCreatedAt(now); token.setExpiresAt(now.plus(LIFETIME));
        repository.save(token);
        return new IssuedRefreshToken(raw, token);
    }

    public RefreshToken requireUsable(String rawToken) {
        RefreshToken token = repository.findByTokenHash(hash(rawToken)).orElseThrow(this::invalidToken);
        if (!token.isUsable(Instant.now())) throw invalidToken();
        return token;
    }

    public IssuedRefreshToken rotate(RefreshToken current) {
        IssuedRefreshToken replacement = issue(current.getUserUuid());
        current.setRevokedAt(Instant.now());
        current.setReplacedByUuid(replacement.entity().getUuid());
        repository.save(current);
        return replacement;
    }

    public void revoke(String rawToken) {
        repository.findByTokenHash(hash(rawToken)).ifPresent(token -> {
            if (token.getRevokedAt() == null) { token.setRevokedAt(Instant.now()); repository.save(token); }
        });
    }

    private BusinessException invalidToken() { return new BusinessException(ErrorCode.IDENTITY_003,
        HttpStatus.UNAUTHORIZED, "Refresh token is invalid, expired, or revoked."); }
    private String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
            .digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException exception) { throw new IllegalStateException("SHA-256 is unavailable.", exception); }
    }
    public record IssuedRefreshToken(String rawToken, RefreshToken entity) { }
}
