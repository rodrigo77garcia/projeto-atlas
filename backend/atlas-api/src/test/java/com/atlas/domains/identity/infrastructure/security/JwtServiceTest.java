package com.atlas.domains.identity.infrastructure.security;

import com.atlas.domains.identity.domain.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "atlas-test-secret-key-with-at-least-32-chars";

    @Test
    void generatesAccessTokenWithExpectedClaims() {
        JwtProperties properties = new JwtProperties();
        properties.setIssuer("atlas-test");
        properties.setSecret(SECRET);
        properties.setExpiration(Duration.ofMinutes(15));
        properties.setAudience("atlas-api-test");

        User user = new User();
        user.setUuid(UUID.randomUUID());
        user.setName("Atlas User");
        user.setEmail("atlas.user@example.com");

        JwtService jwtService = new JwtService(properties);

        String token = jwtService.generateAccessToken(user);

        var claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(token).isNotBlank();
        assertThat(claims.getIssuer()).isEqualTo("atlas-test");
        assertThat(claims.getSubject()).isEqualTo(user.getUuid().toString());
        assertThat(claims.get("email", String.class)).isEqualTo(user.getEmail());
        assertThat(claims.get("name", String.class)).isEqualTo(user.getName());
        assertThat(claims.getAudience()).contains("atlas-api-test");
        assertThat(jwtService.validateToken(token)).isTrue();
        assertThat(jwtService.extractSubject(token)).isEqualTo(user.getUuid().toString());
        assertThat(jwtService.accessTokenExpirationSeconds()).isEqualTo(900L);
    }

    @Test
    void rejectsExpiredAccessToken() {
        JwtProperties properties = new JwtProperties();
        properties.setIssuer("atlas-test");
        properties.setSecret(SECRET);
        properties.setExpiration(Duration.ofSeconds(-1));
        properties.setAudience("atlas-api-test");

        User user = new User();
        user.setUuid(UUID.randomUUID());
        user.setName("Atlas User");
        user.setEmail("atlas.user@example.com");

        JwtService jwtService = new JwtService(properties);

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.validateToken(token)).isFalse();
    }
}
