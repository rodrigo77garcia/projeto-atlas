package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.application.mapper.DriverPlatformMapper;
import com.atlas.domains.driver.domain.entity.DriverPlatform;
import com.atlas.domains.driver.domain.exception.DriverPlatformNotFoundException;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindDriverPlatformUseCase {

    private final DriverPlatformRepository driverPlatformRepository;
    private final DriverPlatformMapper driverPlatformMapper;

    public FindDriverPlatformUseCase(
            DriverPlatformRepository driverPlatformRepository,
            DriverPlatformMapper driverPlatformMapper) {
        this.driverPlatformRepository = driverPlatformRepository;
        this.driverPlatformMapper = driverPlatformMapper;
    }

    @Transactional(readOnly = true)
    public DriverPlatformResponse execute(UUID userUuid, UUID platformUuid) {
        DriverPlatform driverPlatform = driverPlatformRepository.findByUuidAndUserUuid(platformUuid, userUuid)
                .orElseThrow(() -> new DriverPlatformNotFoundException("Driver platform was not found."));

        return driverPlatformMapper.toResponse(driverPlatform);
    }
}
