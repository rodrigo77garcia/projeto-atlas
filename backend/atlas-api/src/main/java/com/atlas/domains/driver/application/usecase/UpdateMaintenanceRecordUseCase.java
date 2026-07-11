package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.MaintenanceRecordRequest;
import com.atlas.domains.driver.api.response.MaintenanceRecordResponse;
import com.atlas.domains.driver.application.mapper.MaintenanceRecordMapper;
import com.atlas.domains.driver.application.validator.MaintenanceRecordValidator;
import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import com.atlas.domains.driver.domain.exception.MaintenanceRecordNotFoundException;
import com.atlas.domains.driver.domain.repository.MaintenanceRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateMaintenanceRecordUseCase {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceRecordMapper maintenanceRecordMapper;
    private final MaintenanceRecordValidator maintenanceRecordValidator;

    public UpdateMaintenanceRecordUseCase(
            MaintenanceRecordRepository maintenanceRecordRepository,
            MaintenanceRecordMapper maintenanceRecordMapper,
            MaintenanceRecordValidator maintenanceRecordValidator) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.maintenanceRecordMapper = maintenanceRecordMapper;
        this.maintenanceRecordValidator = maintenanceRecordValidator;
    }

    @Transactional
    public MaintenanceRecordResponse execute(UUID userUuid, UUID maintenanceRecordUuid, MaintenanceRecordRequest request) {
        MaintenanceRecord maintenanceRecord = maintenanceRecordRepository.findByUuidAndUserUuid(maintenanceRecordUuid, userUuid)
                .orElseThrow(() -> new MaintenanceRecordNotFoundException("Maintenance record was not found."));

        maintenanceRecordValidator.validate(userUuid, request);

        maintenanceRecordMapper.updateEntity(request, maintenanceRecord);
        maintenanceRecord.setUpdatedAt(Instant.now());

        MaintenanceRecord savedMaintenanceRecord = maintenanceRecordRepository.save(maintenanceRecord);
        return maintenanceRecordMapper.toResponse(savedMaintenanceRecord);
    }
}
