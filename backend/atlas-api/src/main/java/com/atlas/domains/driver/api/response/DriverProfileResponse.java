package com.atlas.domains.driver.api.response;

import com.atlas.domains.driver.domain.model.WorkMode;
import java.time.Instant;
import java.util.UUID;

public record DriverProfileResponse(UUID uuid, WorkMode workMode, Integer weeklyHours,
        String city, Instant createdAt, Instant updatedAt) { }
