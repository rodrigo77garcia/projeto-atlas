package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.MaintenanceRecordResponse;
import com.atlas.domains.driver.application.mapper.MaintenanceRecordMapper;
import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import com.atlas.domains.driver.domain.exception.MaintenanceRecordNotFoundException;
import com.atlas.domains.driver.domain.repository.MaintenanceRecordRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindMaintenanceRecordUseCase {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceRecordMapper maintenanceRecordMapper;

    public FindMaintenanceRecordUseCase(
            MaintenanceRecordRepository maintenanceRecordRepository,
            MaintenanceRecordMapper maintenanceRecordMapper) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.maintenanceRecordMapper = maintenanceRecordMapper;
    }

    @Transactional(readOnly = true)
    public MaintenanceRecordResponse execute(UUID userUuid, UUID maintenanceRecordUuid) {
        MaintenanceRecord maintenanceRecord = maintenanceRecordRepository.findByUuidAndUserUuid(maintenanceRecordUuid, userUuid)
                .orElseThrow(() -> new MaintenanceRecordNotFoundException("Maintenance record was not found."));

        return maintenanceRecordMapper.toResponse(maintenanceRecord);
    }
}
