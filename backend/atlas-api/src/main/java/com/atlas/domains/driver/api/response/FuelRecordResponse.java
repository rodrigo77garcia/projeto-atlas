package com.atlas.domains.driver.api.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FuelRecordResponse(
        UUID uuid,
        UUID vehicleUuid,
        BigDecimal liters,
        BigDecimal pricePerLiter,
        BigDecimal totalAmount,
        BigDecimal odometerKm,
        Instant occurredAt,
        Boolean fullTank,
        String notes,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
