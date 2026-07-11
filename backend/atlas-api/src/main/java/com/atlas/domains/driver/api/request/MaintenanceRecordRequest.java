package com.atlas.domains.driver.api.request;

import com.atlas.domains.driver.domain.model.MaintenanceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MaintenanceRecordRequest(
        @NotNull UUID vehicleUuid,
        @NotNull MaintenanceType maintenanceType,
        @Size(max = 255) String description,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal amount,
        @NotNull @DecimalMin(value = "0.00") BigDecimal odometerKm,
        @NotNull Instant occurredAt,
        @DecimalMin(value = "0.00") BigDecimal nextServiceOdometerKm,
        Instant nextServiceDate,
        @Size(max = 100) String workshop,
        @Size(max = 255) String notes) {
}
