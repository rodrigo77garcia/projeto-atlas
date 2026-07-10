package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.application.mapper.FuelRecordMapper;
import com.atlas.domains.driver.domain.repository.FuelRecordRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListFuelRecordsUseCase {

    private final FuelRecordRepository fuelRecordRepository;
    private final FuelRecordMapper fuelRecordMapper;

    public ListFuelRecordsUseCase(
            FuelRecordRepository fuelRecordRepository,
            FuelRecordMapper fuelRecordMapper) {
        this.fuelRecordRepository = fuelRecordRepository;
        this.fuelRecordMapper = fuelRecordMapper;
    }

    @Transactional(readOnly = true)
    public List<FuelRecordResponse> execute(UUID userUuid) {
        return fuelRecordRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid)
                .stream()
                .map(fuelRecordMapper::toResponse)
                .toList();
    }
}
