package com.atlas.domains.driver.api.request;

import com.atlas.domains.driver.domain.model.FuelType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record VehicleRequest(
        @NotBlank @Size(max = 100) String nickname,
        @Size(max = 20) String plate,
        @NotBlank @Size(max = 100) String brand,
        @NotBlank @Size(max = 100) String model,
        @NotNull @Min(1950) Integer manufactureYear,
        @NotNull @Min(1950) Integer modelYear,
        @NotNull FuelType fuelType,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal averageConsumptionKmPerLiter) {
}
