package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.DriverProfileResponse;
import com.atlas.domains.driver.domain.repository.DriverProfileRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetDriverProfileUseCase {
    private final DriverProfileRepository repository;
    public GetDriverProfileUseCase(DriverProfileRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public Optional<DriverProfileResponse> execute(UUID userUuid) { return repository.findByUserUuid(userUuid)
        .map(value -> new DriverProfileResponse(value.getUuid(), value.getWorkMode(), value.getWeeklyHours(),
            value.getCity(), value.getCreatedAt(), value.getUpdatedAt())); }
}
