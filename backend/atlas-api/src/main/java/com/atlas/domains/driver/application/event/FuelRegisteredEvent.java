package com.atlas.domains.driver.application.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FuelRegisteredEvent(
        UUID eventId,
        UUID userUuid,
        UUID fuelRecordUuid,
        UUID vehicleUuid,
        BigDecimal amount,
        Instant occurredAt) {
}
