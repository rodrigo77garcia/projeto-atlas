package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.domain.entity.FuelRecord;
import com.atlas.domains.driver.domain.exception.FuelRecordNotFoundException;
import com.atlas.domains.driver.domain.repository.FuelRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteFuelRecordUseCase {

    private final FuelRecordRepository fuelRecordRepository;

    public DeleteFuelRecordUseCase(FuelRecordRepository fuelRecordRepository) {
        this.fuelRecordRepository = fuelRecordRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID fuelRecordUuid) {
        FuelRecord fuelRecord = fuelRecordRepository.findByUuidAndUserUuid(fuelRecordUuid, userUuid)
                .orElseThrow(() -> new FuelRecordNotFoundException("Fuel record was not found."));

        fuelRecord.setActive(false);
        fuelRecord.setUpdatedAt(Instant.now());
        fuelRecordRepository.save(fuelRecord);
    }
}
