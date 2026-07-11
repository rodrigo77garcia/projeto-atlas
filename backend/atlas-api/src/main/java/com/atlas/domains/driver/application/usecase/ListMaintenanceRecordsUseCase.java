package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.MaintenanceRecordResponse;
import com.atlas.domains.driver.application.mapper.MaintenanceRecordMapper;
import com.atlas.domains.driver.domain.repository.MaintenanceRecordRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListMaintenanceRecordsUseCase {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceRecordMapper maintenanceRecordMapper;

    public ListMaintenanceRecordsUseCase(
            MaintenanceRecordRepository maintenanceRecordRepository,
            MaintenanceRecordMapper maintenanceRecordMapper) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.maintenanceRecordMapper = maintenanceRecordMapper;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRecordResponse> execute(UUID userUuid) {
        return maintenanceRecordRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid)
                .stream()
                .map(maintenanceRecordMapper::toResponse)
                .toList();
    }
}
