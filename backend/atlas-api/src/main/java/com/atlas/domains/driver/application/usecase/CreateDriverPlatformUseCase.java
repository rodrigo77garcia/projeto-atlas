package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.DriverPlatformRequest;
import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.application.mapper.DriverPlatformMapper;
import com.atlas.domains.driver.application.validator.DriverPlatformValidator;
import com.atlas.domains.driver.domain.entity.DriverPlatform;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateDriverPlatformUseCase {

    private final DriverPlatformRepository driverPlatformRepository;
    private final DriverPlatformMapper driverPlatformMapper;
    private final DriverPlatformValidator driverPlatformValidator;

    public CreateDriverPlatformUseCase(
            DriverPlatformRepository driverPlatformRepository,
            DriverPlatformMapper driverPlatformMapper,
            DriverPlatformValidator driverPlatformValidator) {
        this.driverPlatformRepository = driverPlatformRepository;
        this.driverPlatformMapper = driverPlatformMapper;
        this.driverPlatformValidator = driverPlatformValidator;
    }

    @Transactional
    public DriverPlatformResponse execute(UUID userUuid, DriverPlatformRequest request) {
        DriverPlatformRequest normalizedRequest = normalize(request);
        driverPlatformValidator.validateCreate(userUuid, normalizedRequest);

        Instant now = Instant.now();
        DriverPlatform driverPlatform = driverPlatformMapper.toEntity(normalizedRequest);
        driverPlatform.setUuid(UUID.randomUUID());
        driverPlatform.setUserUuid(userUuid);
        driverPlatform.setActive(true);
        driverPlatform.setCreatedAt(now);
        driverPlatform.setUpdatedAt(now);

        DriverPlatform savedDriverPlatform = driverPlatformRepository.save(driverPlatform);
        return driverPlatformMapper.toResponse(savedDriverPlatform);
    }

    private DriverPlatformRequest normalize(DriverPlatformRequest request) {
        return new DriverPlatformRequest(request.name().trim());
    }
}
