package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.application.mapper.FuelRecordMapper;
import com.atlas.domains.driver.domain.entity.FuelRecord;
import com.atlas.domains.driver.domain.exception.FuelRecordNotFoundException;
import com.atlas.domains.driver.domain.repository.FuelRecordRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindFuelRecordUseCase {

    private final FuelRecordRepository fuelRecordRepository;
    private final FuelRecordMapper fuelRecordMapper;

    public FindFuelRecordUseCase(
            FuelRecordRepository fuelRecordRepository,
            FuelRecordMapper fuelRecordMapper) {
        this.fuelRecordRepository = fuelRecordRepository;
        this.fuelRecordMapper = fuelRecordMapper;
    }

    @Transactional(readOnly = true)
    public FuelRecordResponse execute(UUID userUuid, UUID fuelRecordUuid) {
        FuelRecord fuelRecord = fuelRecordRepository.findByUuidAndUserUuid(fuelRecordUuid, userUuid)
                .orElseThrow(() -> new FuelRecordNotFoundException("Fuel record was not found."));

        return fuelRecordMapper.toResponse(fuelRecord);
    }
}
