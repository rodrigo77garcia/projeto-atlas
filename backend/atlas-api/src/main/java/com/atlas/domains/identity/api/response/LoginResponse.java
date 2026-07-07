package com.atlas.domains.identity.api.response;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn) {
}
