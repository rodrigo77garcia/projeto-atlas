package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.DriverPlatformRequest;
import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.application.mapper.DriverPlatformMapper;
import com.atlas.domains.driver.application.validator.DriverPlatformValidator;
import com.atlas.domains.driver.domain.entity.DriverPlatform;
import com.atlas.domains.driver.domain.exception.DriverPlatformNotFoundException;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateDriverPlatformUseCase {

    private final DriverPlatformRepository driverPlatformRepository;
    private final DriverPlatformMapper driverPlatformMapper;
    private final DriverPlatformValidator driverPlatformValidator;

    public UpdateDriverPlatformUseCase(
            DriverPlatformRepository driverPlatformRepository,
            DriverPlatformMapper driverPlatformMapper,
            DriverPlatformValidator driverPlatformValidator) {
        this.driverPlatformRepository = driverPlatformRepository;
        this.driverPlatformMapper = driverPlatformMapper;
        this.driverPlatformValidator = driverPlatformValidator;
    }

    @Transactional
    public DriverPlatformResponse execute(UUID userUuid, UUID platformUuid, DriverPlatformRequest request) {
        DriverPlatform driverPlatform = driverPlatformRepository.findByUuidAndUserUuid(platformUuid, userUuid)
                .orElseThrow(() -> new DriverPlatformNotFoundException("Driver platform was not found."));

        DriverPlatformRequest normalizedRequest = normalize(request);
        driverPlatformValidator.validateUpdate(userUuid, platformUuid, normalizedRequest);

        driverPlatformMapper.updateEntity(normalizedRequest, driverPlatform);
        driverPlatform.setUpdatedAt(Instant.now());

        DriverPlatform savedDriverPlatform = driverPlatformRepository.save(driverPlatform);
        return driverPlatformMapper.toResponse(savedDriverPlatform);
    }

    private DriverPlatformRequest normalize(DriverPlatformRequest request) {
        return new DriverPlatformRequest(request.name().trim());
    }
}
