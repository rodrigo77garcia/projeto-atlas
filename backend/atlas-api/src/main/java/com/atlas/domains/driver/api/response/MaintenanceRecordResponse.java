package com.atlas.domains.driver.api.response;

import com.atlas.domains.driver.domain.model.MaintenanceType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MaintenanceRecordResponse(
        UUID uuid,
        UUID vehicleUuid,
        MaintenanceType maintenanceType,
        String description,
        BigDecimal amount,
        BigDecimal odometerKm,
        Instant occurredAt,
        BigDecimal nextServiceOdometerKm,
        Instant nextServiceDate,
        String workshop,
        String notes,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
