package com.atlas.domains.driver.application.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RideCompletedEvent(
        UUID eventId,
        UUID userUuid,
        UUID rideUuid,
        UUID vehicleUuid,
        UUID platformUuid,
        BigDecimal grossAmount,
        BigDecimal tipsAmount,
        Instant occurredAt) {
}
