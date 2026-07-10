package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.FuelRecordRequest;
import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.application.mapper.FuelRecordMapper;
import com.atlas.domains.driver.application.validator.FuelRecordValidator;
import com.atlas.domains.driver.domain.entity.FuelRecord;
import com.atlas.domains.driver.domain.exception.FuelRecordNotFoundException;
import com.atlas.domains.driver.domain.repository.FuelRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateFuelRecordUseCase {

    private final FuelRecordRepository fuelRecordRepository;
    private final FuelRecordMapper fuelRecordMapper;
    private final FuelRecordValidator fuelRecordValidator;

    public UpdateFuelRecordUseCase(
            FuelRecordRepository fuelRecordRepository,
            FuelRecordMapper fuelRecordMapper,
            FuelRecordValidator fuelRecordValidator) {
        this.fuelRecordRepository = fuelRecordRepository;
        this.fuelRecordMapper = fuelRecordMapper;
        this.fuelRecordValidator = fuelRecordValidator;
    }

    @Transactional
    public FuelRecordResponse execute(UUID userUuid, UUID fuelRecordUuid, FuelRecordRequest request) {
        FuelRecord fuelRecord = fuelRecordRepository.findByUuidAndUserUuid(fuelRecordUuid, userUuid)
                .orElseThrow(() -> new FuelRecordNotFoundException("Fuel record was not found."));

        fuelRecordValidator.validate(userUuid, request);

        fuelRecordMapper.updateEntity(request, fuelRecord);
        fuelRecord.setUpdatedAt(Instant.now());

        FuelRecord savedFuelRecord = fuelRecordRepository.save(fuelRecord);
        return fuelRecordMapper.toResponse(savedFuelRecord);
    }
}
