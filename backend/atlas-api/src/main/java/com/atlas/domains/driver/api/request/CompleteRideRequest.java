package com.atlas.domains.driver.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record CompleteRideRequest(
        @NotNull Instant finishedAt,
        @NotNull @DecimalMin(value = "0.00") BigDecimal distanceKm,
        @NotNull @DecimalMin(value = "0.00") BigDecimal grossAmount,
        @NotNull @DecimalMin(value = "0.00") BigDecimal tipsAmount,
        @NotNull @DecimalMin(value = "0.00") BigDecimal tollAmount) {
}
