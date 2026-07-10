package com.atlas.domains.driver.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FuelRecordRequest(
        @NotNull UUID vehicleUuid,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal liters,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal pricePerLiter,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal totalAmount,
        @NotNull @DecimalMin(value = "0.00") BigDecimal odometerKm,
        @NotNull Instant occurredAt,
        @NotNull Boolean fullTank,
        @Size(max = 255) String notes) {
}
