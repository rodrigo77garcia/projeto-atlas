package com.atlas.domains.driver.api.response;

import com.atlas.domains.driver.domain.model.RideStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RideResponse(
        UUID uuid,
        UUID vehicleUuid,
        UUID platformUuid,
        Instant startedAt,
        Instant finishedAt,
        BigDecimal distanceKm,
        BigDecimal grossAmount,
        BigDecimal tipsAmount,
        BigDecimal tollAmount,
        RideStatus status,
        String notes,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
