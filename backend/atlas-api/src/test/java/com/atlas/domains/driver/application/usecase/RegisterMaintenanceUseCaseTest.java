package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.MaintenanceRecordRequest;
import com.atlas.domains.driver.api.response.MaintenanceRecordResponse;
import com.atlas.domains.driver.application.mapper.MaintenanceRecordMapper;
import com.atlas.domains.driver.application.validator.MaintenanceRecordValidator;
import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import com.atlas.domains.driver.domain.model.MaintenanceType;
import com.atlas.domains.driver.domain.repository.MaintenanceRecordRepository;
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
class RegisterMaintenanceUseCaseTest {

    @Mock
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Mock
    private MaintenanceRecordMapper maintenanceRecordMapper;

    @Mock
    private MaintenanceRecordValidator maintenanceRecordValidator;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private RegisterMaintenanceUseCase registerMaintenanceUseCase;

    @Test
    void registersMaintenanceForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        UUID vehicleUuid = UUID.randomUUID();
        Instant occurredAt = Instant.now();
        Instant nextServiceDate = occurredAt.plusSeconds(7_776_000);
        MaintenanceRecordRequest request = new MaintenanceRecordRequest(
                vehicleUuid,
                MaintenanceType.OIL_CHANGE,
                "Oil change",
                new BigDecimal("180.00"),
                new BigDecimal("30000.00"),
                occurredAt,
                new BigDecimal("40000.00"),
                nextServiceDate,
                "Trusted Workshop",
                "Synthetic oil");

        MaintenanceRecord maintenanceRecord = new MaintenanceRecord();
        maintenanceRecord.setVehicleUuid(vehicleUuid);
        maintenanceRecord.setMaintenanceType(request.maintenanceType());
        maintenanceRecord.setDescription(request.description());
        maintenanceRecord.setAmount(request.amount());
        maintenanceRecord.setOdometerKm(request.odometerKm());
        maintenanceRecord.setOccurredAt(request.occurredAt());
        maintenanceRecord.setNextServiceOdometerKm(request.nextServiceOdometerKm());
        maintenanceRecord.setNextServiceDate(request.nextServiceDate());
        maintenanceRecord.setWorkshop(request.workshop());
        maintenanceRecord.setNotes(request.notes());

        MaintenanceRecord savedMaintenanceRecord = new MaintenanceRecord();
        savedMaintenanceRecord.setUuid(UUID.randomUUID());
        savedMaintenanceRecord.setUserUuid(userUuid);
        savedMaintenanceRecord.setVehicleUuid(vehicleUuid);
        savedMaintenanceRecord.setMaintenanceType(request.maintenanceType());
        savedMaintenanceRecord.setDescription(request.description());
        savedMaintenanceRecord.setAmount(request.amount());
        savedMaintenanceRecord.setOdometerKm(request.odometerKm());
        savedMaintenanceRecord.setOccurredAt(request.occurredAt());
        savedMaintenanceRecord.setNextServiceOdometerKm(request.nextServiceOdometerKm());
        savedMaintenanceRecord.setNextServiceDate(request.nextServiceDate());
        savedMaintenanceRecord.setWorkshop(request.workshop());
        savedMaintenanceRecord.setNotes(request.notes());
        savedMaintenanceRecord.setActive(true);
        savedMaintenanceRecord.setCreatedAt(Instant.now());
        savedMaintenanceRecord.setUpdatedAt(Instant.now());

        MaintenanceRecordResponse response = new MaintenanceRecordResponse(
                savedMaintenanceRecord.getUuid(),
                savedMaintenanceRecord.getVehicleUuid(),
                savedMaintenanceRecord.getMaintenanceType(),
                savedMaintenanceRecord.getDescription(),
                savedMaintenanceRecord.getAmount(),
                savedMaintenanceRecord.getOdometerKm(),
                savedMaintenanceRecord.getOccurredAt(),
                savedMaintenanceRecord.getNextServiceOdometerKm(),
                savedMaintenanceRecord.getNextServiceDate(),
                savedMaintenanceRecord.getWorkshop(),
                savedMaintenanceRecord.getNotes(),
                savedMaintenanceRecord.getActive(),
                savedMaintenanceRecord.getCreatedAt(),
                savedMaintenanceRecord.getUpdatedAt());

        when(maintenanceRecordMapper.toEntity(request)).thenReturn(maintenanceRecord);
        when(maintenanceRecordRepository.save(maintenanceRecord)).thenReturn(savedMaintenanceRecord);
        when(maintenanceRecordMapper.toResponse(savedMaintenanceRecord)).thenReturn(response);

        MaintenanceRecordResponse result = registerMaintenanceUseCase.execute(userUuid, request);

        ArgumentCaptor<MaintenanceRecord> maintenanceCaptor = ArgumentCaptor.forClass(MaintenanceRecord.class);
        verify(maintenanceRecordValidator).validate(userUuid, request);
        verify(maintenanceRecordRepository).save(maintenanceCaptor.capture());
        verify(applicationEventPublisher).publishEvent(org.mockito.ArgumentMatchers.any(
                com.atlas.domains.driver.application.event.MaintenanceRegisteredEvent.class));

        MaintenanceRecord persistedMaintenanceRecord = maintenanceCaptor.getValue();
        assertThat(persistedMaintenanceRecord.getUuid()).isNotNull();
        assertThat(persistedMaintenanceRecord.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedMaintenanceRecord.getActive()).isTrue();
        assertThat(persistedMaintenanceRecord.getCreatedAt()).isNotNull();
        assertThat(persistedMaintenanceRecord.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
