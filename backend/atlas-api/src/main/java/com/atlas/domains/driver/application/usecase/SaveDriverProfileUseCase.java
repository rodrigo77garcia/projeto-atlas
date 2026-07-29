package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.DriverProfileRequest;
import com.atlas.domains.driver.api.response.DriverProfileResponse;
import com.atlas.domains.driver.domain.entity.DriverProfile;
import com.atlas.domains.driver.domain.repository.DriverProfileRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SaveDriverProfileUseCase {
    private final DriverProfileRepository repository;
    public SaveDriverProfileUseCase(DriverProfileRepository repository) { this.repository = repository; }
    @Transactional
    public DriverProfileResponse execute(UUID userUuid, DriverProfileRequest request) {
        Instant now = Instant.now();
        DriverProfile value = repository.findByUserUuid(userUuid).orElseGet(() -> {
            DriverProfile created = new DriverProfile(); created.setUuid(UUID.randomUUID());
            created.setUserUuid(userUuid); created.setCreatedAt(now); return created; });
        value.setWorkMode(request.workMode()); value.setWeeklyHours(request.weeklyHours());
        value.setCity(request.city() == null || request.city().isBlank() ? null : request.city().trim());
        value.setUpdatedAt(now); value = repository.save(value);
        return new DriverProfileResponse(value.getUuid(), value.getWorkMode(), value.getWeeklyHours(),
            value.getCity(), value.getCreatedAt(), value.getUpdatedAt());
    }
}
