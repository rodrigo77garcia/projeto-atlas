package com.atlas.domains.driver.application.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MaintenanceRegisteredEvent(
        UUID eventId,
        UUID userUuid,
        UUID maintenanceRecordUuid,
        UUID vehicleUuid,
        BigDecimal amount,
        Instant occurredAt) {
}
