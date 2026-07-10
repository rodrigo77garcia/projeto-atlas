package com.atlas.domains.driver.api.response;

import java.time.Instant;
import java.util.UUID;

public record DriverPlatformResponse(
        UUID uuid,
        String name,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
