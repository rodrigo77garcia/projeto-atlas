package com.atlas.domains.identity.api.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(
        UUID uuid,
        String name,
        String email,
        Boolean enabled,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
