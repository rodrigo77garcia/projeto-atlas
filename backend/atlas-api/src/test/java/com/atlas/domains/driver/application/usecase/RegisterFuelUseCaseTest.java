package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.FuelRecordRequest;
import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.application.mapper.FuelRecordMapper;
import com.atlas.domains.driver.application.validator.FuelRecordValidator;
import com.atlas.domains.driver.domain.entity.FuelRecord;
import com.atlas.domains.driver.domain.repository.FuelRecordRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterFuelUseCaseTest {

    @Mock
    private FuelRecordRepository fuelRecordRepository;

    @Mock
    private FuelRecordMapper fuelRecordMapper;

    @Mock
    private FuelRecordValidator fuelRecordValidator;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private RegisterFuelUseCase registerFuelUseCase;

    @Test
    void registersFuelForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        UUID vehicleUuid = UUID.randomUUID();
        Instant occurredAt = Instant.now();
        FuelRecordRequest request = new FuelRecordRequest(
                vehicleUuid,
                new BigDecimal("40.000"),
                new BigDecimal("5.500"),
                new BigDecimal("220.00"),
                new BigDecimal("30000.00"),
                occurredAt,
                true,
                "Full tank");

        FuelRecord fuelRecord = new FuelRecord();
        fuelRecord.setVehicleUuid(vehicleUuid);
        fuelRecord.setLiters(request.liters());
        fuelRecord.setPricePerLiter(request.pricePerLiter());
        fuelRecord.setTotalAmount(request.totalAmount());
        fuelRecord.setOdometerKm(request.odometerKm());
        fuelRecord.setOccurredAt(occurredAt);
        fuelRecord.setFullTank(true);
        fuelRecord.setNotes("Full tank");

        FuelRecord savedFuelRecord = new FuelRecord();
        savedFuelRecord.setUuid(UUID.randomUUID());
        savedFuelRecord.setUserUuid(userUuid);
        savedFuelRecord.setVehicleUuid(vehicleUuid);
        savedFuelRecord.setLiters(request.liters());
        savedFuelRecord.setPricePerLiter(request.pricePerLiter());
        savedFuelRecord.setTotalAmount(request.totalAmount());
        savedFuelRecord.setOdometerKm(request.odometerKm());
        savedFuelRecord.setOccurredAt(occurredAt);
        savedFuelRecord.setFullTank(true);
        savedFuelRecord.setNotes("Full tank");
        savedFuelRecord.setActive(true);
        savedFuelRecord.setCreatedAt(Instant.now());
        savedFuelRecord.setUpdatedAt(Instant.now());

        FuelRecordResponse response = new FuelRecordResponse(
                savedFuelRecord.getUuid(),
                savedFuelRecord.getVehicleUuid(),
                savedFuelRecord.getLiters(),
                savedFuelRecord.getPricePerLiter(),
                savedFuelRecord.getTotalAmount(),
                savedFuelRecord.getOdometerKm(),
                savedFuelRecord.getOccurredAt(),
                savedFuelRecord.getFullTank(),
                savedFuelRecord.getNotes(),
                savedFuelRecord.getActive(),
                savedFuelRecord.getCreatedAt(),
                savedFuelRecord.getUpdatedAt());

        when(fuelRecordMapper.toEntity(request)).thenReturn(fuelRecord);
        when(fuelRecordRepository.save(fuelRecord)).thenReturn(savedFuelRecord);
        when(fuelRecordMapper.toResponse(savedFuelRecord)).thenReturn(response);

        FuelRecordResponse result = registerFuelUseCase.execute(userUuid, request);

        ArgumentCaptor<FuelRecord> fuelCaptor = ArgumentCaptor.forClass(FuelRecord.class);
        verify(fuelRecordValidator).validate(userUuid, request);
        verify(fuelRecordRepository).save(fuelCaptor.capture());
        verify(applicationEventPublisher).publishEvent(org.mockito.ArgumentMatchers.any(
                com.atlas.domains.driver.application.event.FuelRegisteredEvent.class));

        FuelRecord persistedFuelRecord = fuelCaptor.getValue();
        assertThat(persistedFuelRecord.getUuid()).isNotNull();
        assertThat(persistedFuelRecord.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedFuelRecord.getActive()).isTrue();
        assertThat(persistedFuelRecord.getCreatedAt()).isNotNull();
        assertThat(persistedFuelRecord.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
