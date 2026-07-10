package com.atlas.domains.driver.api.response;

import com.atlas.domains.driver.domain.model.FuelType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record VehicleResponse(
        UUID uuid,
        String nickname,
        String plate,
        String brand,
        String model,
        Integer manufactureYear,
        Integer modelYear,
        FuelType fuelType,
        BigDecimal averageConsumptionKmPerLiter,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
