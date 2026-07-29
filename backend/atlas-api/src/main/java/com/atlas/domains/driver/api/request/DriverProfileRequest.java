package com.atlas.domains.driver.api.request;

import com.atlas.domains.driver.domain.model.WorkMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DriverProfileRequest(
        @NotNull WorkMode workMode,
        @NotNull @Min(1) @Max(168) Integer weeklyHours,
        @Size(max = 120) String city) { }
