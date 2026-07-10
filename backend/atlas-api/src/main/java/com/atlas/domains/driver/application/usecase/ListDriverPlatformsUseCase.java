package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.application.mapper.DriverPlatformMapper;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListDriverPlatformsUseCase {

    private final DriverPlatformRepository driverPlatformRepository;
    private final DriverPlatformMapper driverPlatformMapper;

    public ListDriverPlatformsUseCase(
            DriverPlatformRepository driverPlatformRepository,
            DriverPlatformMapper driverPlatformMapper) {
        this.driverPlatformRepository = driverPlatformRepository;
        this.driverPlatformMapper = driverPlatformMapper;
    }

    @Transactional(readOnly = true)
    public List<DriverPlatformResponse> execute(UUID userUuid) {
        return driverPlatformRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid)
                .stream()
                .map(driverPlatformMapper::toResponse)
                .toList();
    }
}
