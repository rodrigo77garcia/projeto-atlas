package com.atlas.domains.driver.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RideRequest(
        @NotNull UUID vehicleUuid,
        @NotNull UUID platformUuid,
        @NotNull Instant startedAt,
        Instant finishedAt,
        @DecimalMin(value = "0.00") BigDecimal distanceKm,
        @DecimalMin(value = "0.00") BigDecimal grossAmount,
        @DecimalMin(value = "0.00") BigDecimal tipsAmount,
        @DecimalMin(value = "0.00") BigDecimal tollAmount,
        @Size(max = 255) String notes) {
}
