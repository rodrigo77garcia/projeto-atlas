package com.atlas.domains.driver.application.validator;

import com.atlas.domains.driver.api.request.DriverPlatformRequest;
import com.atlas.domains.driver.domain.exception.DriverPlatformAlreadyExistsException;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import com.atlas.platform.exception.ValidationException;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DriverPlatformValidator {

    private final DriverPlatformRepository driverPlatformRepository;

    public DriverPlatformValidator(DriverPlatformRepository driverPlatformRepository) {
        this.driverPlatformRepository = driverPlatformRepository;
    }

    public void validateCreate(UUID userUuid, DriverPlatformRequest request) {
        validateName(request);
        if (driverPlatformRepository.existsByUserUuidAndNameIgnoreCase(userUuid, normalizedName(request))) {
            throw new DriverPlatformAlreadyExistsException("A driver platform with this name already exists.");
        }
    }

    public void validateUpdate(UUID userUuid, UUID platformUuid, DriverPlatformRequest request) {
        validateName(request);
        if (driverPlatformRepository.existsByUserUuidAndNameIgnoreCaseAndUuidNot(
                userUuid,
                normalizedName(request),
                platformUuid)) {
            throw new DriverPlatformAlreadyExistsException("A driver platform with this name already exists.");
        }
    }

    private void validateName(DriverPlatformRequest request) {
        if (normalizedName(request).length() < 2) {
            throw new ValidationException("Driver platform name must have at least 2 characters.");
        }
    }

    private String normalizedName(DriverPlatformRequest request) {
        return request.name().trim();
    }
}
