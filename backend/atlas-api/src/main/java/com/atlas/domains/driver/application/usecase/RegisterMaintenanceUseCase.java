package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.MaintenanceRecordRequest;
import com.atlas.domains.driver.api.response.MaintenanceRecordResponse;
import com.atlas.domains.driver.application.mapper.MaintenanceRecordMapper;
import com.atlas.domains.driver.application.validator.MaintenanceRecordValidator;
import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import com.atlas.domains.driver.domain.repository.MaintenanceRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterMaintenanceUseCase {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceRecordMapper maintenanceRecordMapper;
    private final MaintenanceRecordValidator maintenanceRecordValidator;

    public RegisterMaintenanceUseCase(
            MaintenanceRecordRepository maintenanceRecordRepository,
            MaintenanceRecordMapper maintenanceRecordMapper,
            MaintenanceRecordValidator maintenanceRecordValidator) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.maintenanceRecordMapper = maintenanceRecordMapper;
        this.maintenanceRecordValidator = maintenanceRecordValidator;
    }

    @Transactional
    public MaintenanceRecordResponse execute(UUID userUuid, MaintenanceRecordRequest request) {
        maintenanceRecordValidator.validate(userUuid, request);

        Instant now = Instant.now();
        MaintenanceRecord maintenanceRecord = maintenanceRecordMapper.toEntity(request);
        maintenanceRecord.setUuid(UUID.randomUUID());
        maintenanceRecord.setUserUuid(userUuid);
        maintenanceRecord.setActive(true);
        maintenanceRecord.setCreatedAt(now);
        maintenanceRecord.setUpdatedAt(now);

        MaintenanceRecord savedMaintenanceRecord = maintenanceRecordRepository.save(maintenanceRecord);
        return maintenanceRecordMapper.toResponse(savedMaintenanceRecord);
    }
}
