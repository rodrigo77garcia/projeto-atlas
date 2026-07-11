package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import com.atlas.domains.driver.domain.exception.MaintenanceRecordNotFoundException;
import com.atlas.domains.driver.domain.repository.MaintenanceRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteMaintenanceRecordUseCase {

    private final MaintenanceRecordRepository maintenanceRecordRepository;

    public DeleteMaintenanceRecordUseCase(MaintenanceRecordRepository maintenanceRecordRepository) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID maintenanceRecordUuid) {
        MaintenanceRecord maintenanceRecord = maintenanceRecordRepository.findByUuidAndUserUuid(maintenanceRecordUuid, userUuid)
                .orElseThrow(() -> new MaintenanceRecordNotFoundException("Maintenance record was not found."));

        maintenanceRecord.setActive(false);
        maintenanceRecord.setUpdatedAt(Instant.now());
        maintenanceRecordRepository.save(maintenanceRecord);
    }
}
