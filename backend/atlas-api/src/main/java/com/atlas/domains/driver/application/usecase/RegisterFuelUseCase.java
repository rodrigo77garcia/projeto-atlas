package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.FuelRecordRequest;
import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.application.mapper.FuelRecordMapper;
import com.atlas.domains.driver.application.validator.FuelRecordValidator;
import com.atlas.domains.driver.domain.entity.FuelRecord;
import com.atlas.domains.driver.domain.repository.FuelRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterFuelUseCase {

    private final FuelRecordRepository fuelRecordRepository;
    private final FuelRecordMapper fuelRecordMapper;
    private final FuelRecordValidator fuelRecordValidator;

    public RegisterFuelUseCase(
            FuelRecordRepository fuelRecordRepository,
            FuelRecordMapper fuelRecordMapper,
            FuelRecordValidator fuelRecordValidator) {
        this.fuelRecordRepository = fuelRecordRepository;
        this.fuelRecordMapper = fuelRecordMapper;
        this.fuelRecordValidator = fuelRecordValidator;
    }

    @Transactional
    public FuelRecordResponse execute(UUID userUuid, FuelRecordRequest request) {
        fuelRecordValidator.validate(userUuid, request);

        Instant now = Instant.now();
        FuelRecord fuelRecord = fuelRecordMapper.toEntity(request);
        fuelRecord.setUuid(UUID.randomUUID());
        fuelRecord.setUserUuid(userUuid);
        fuelRecord.setActive(true);
        fuelRecord.setCreatedAt(now);
        fuelRecord.setUpdatedAt(now);

        FuelRecord savedFuelRecord = fuelRecordRepository.save(fuelRecord);
        return fuelRecordMapper.toResponse(savedFuelRecord);
    }
}
