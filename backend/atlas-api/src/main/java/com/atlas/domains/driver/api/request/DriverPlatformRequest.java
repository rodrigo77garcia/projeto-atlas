package com.atlas.domains.driver.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DriverPlatformRequest(
        @NotBlank @Size(min = 2, max = 100) String name) {
}
