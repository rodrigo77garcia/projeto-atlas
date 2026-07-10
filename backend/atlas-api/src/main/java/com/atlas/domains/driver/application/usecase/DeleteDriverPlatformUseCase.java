package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.domain.entity.DriverPlatform;
import com.atlas.domains.driver.domain.exception.DriverPlatformNotFoundException;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteDriverPlatformUseCase {

    private final DriverPlatformRepository driverPlatformRepository;

    public DeleteDriverPlatformUseCase(DriverPlatformRepository driverPlatformRepository) {
        this.driverPlatformRepository = driverPlatformRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID platformUuid) {
        DriverPlatform driverPlatform = driverPlatformRepository.findByUuidAndUserUuid(platformUuid, userUuid)
                .orElseThrow(() -> new DriverPlatformNotFoundException("Driver platform was not found."));

        driverPlatform.setActive(false);
        driverPlatform.setUpdatedAt(Instant.now());
        driverPlatformRepository.save(driverPlatform);
    }
}
