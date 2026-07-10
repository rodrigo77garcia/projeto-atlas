package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.RideRequest;
import com.atlas.domains.driver.api.response.RideResponse;
import com.atlas.domains.driver.application.mapper.RideMapper;
import com.atlas.domains.driver.application.validator.RideValidator;
import com.atlas.domains.driver.domain.entity.Ride;
import com.atlas.domains.driver.domain.model.RideStatus;
import com.atlas.domains.driver.domain.repository.RideRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateRideUseCaseTest {

    @Mock
    private RideRepository rideRepository;

    @Mock
    private RideMapper rideMapper;

    @Mock
    private RideValidator rideValidator;

    @InjectMocks
    private CreateRideUseCase createRideUseCase;

    @Test
    void createsRideForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        UUID vehicleUuid = UUID.randomUUID();
        UUID platformUuid = UUID.randomUUID();
        Instant startedAt = Instant.now();
        RideRequest request = new RideRequest(
                vehicleUuid,
                platformUuid,
                startedAt,
                null,
                null,
                null,
                null,
                null,
                "Initial ride");
        RideRequest normalizedRequest = new RideRequest(
                vehicleUuid,
                platformUuid,
                startedAt,
                null,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "Initial ride");

        Ride ride = new Ride();
        ride.setVehicleUuid(vehicleUuid);
        ride.setPlatformUuid(platformUuid);
        ride.setStartedAt(startedAt);
        ride.setDistanceKm(BigDecimal.ZERO);
        ride.setGrossAmount(BigDecimal.ZERO);
        ride.setTipsAmount(BigDecimal.ZERO);
        ride.setTollAmount(BigDecimal.ZERO);
        ride.setNotes("Initial ride");

        Ride savedRide = new Ride();
        savedRide.setUuid(UUID.randomUUID());
        savedRide.setUserUuid(userUuid);
        savedRide.setVehicleUuid(vehicleUuid);
        savedRide.setPlatformUuid(platformUuid);
        savedRide.setStartedAt(startedAt);
        savedRide.setDistanceKm(BigDecimal.ZERO);
        savedRide.setGrossAmount(BigDecimal.ZERO);
        savedRide.setTipsAmount(BigDecimal.ZERO);
        savedRide.setTollAmount(BigDecimal.ZERO);
        savedRide.setStatus(RideStatus.STARTED);
        savedRide.setNotes("Initial ride");
        savedRide.setActive(true);
        savedRide.setCreatedAt(Instant.now());
        savedRide.setUpdatedAt(Instant.now());

        RideResponse response = new RideResponse(
                savedRide.getUuid(),
                savedRide.getVehicleUuid(),
                savedRide.getPlatformUuid(),
                savedRide.getStartedAt(),
                savedRide.getFinishedAt(),
                savedRide.getDistanceKm(),
                savedRide.getGrossAmount(),
                savedRide.getTipsAmount(),
                savedRide.getTollAmount(),
                savedRide.getStatus(),
                savedRide.getNotes(),
                savedRide.getActive(),
                savedRide.getCreatedAt(),
                savedRide.getUpdatedAt());

        when(rideMapper.toEntity(normalizedRequest)).thenReturn(ride);
        when(rideRepository.save(ride)).thenReturn(savedRide);
        when(rideMapper.toResponse(savedRide)).thenReturn(response);

        RideResponse result = createRideUseCase.execute(userUuid, request);

        ArgumentCaptor<Ride> rideCaptor = ArgumentCaptor.forClass(Ride.class);
        verify(rideValidator).validateCreate(userUuid, normalizedRequest);
        verify(rideRepository).save(rideCaptor.capture());

        Ride persistedRide = rideCaptor.getValue();
        assertThat(persistedRide.getUuid()).isNotNull();
        assertThat(persistedRide.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedRide.getStatus()).isEqualTo(RideStatus.STARTED);
        assertThat(persistedRide.getActive()).isTrue();
        assertThat(persistedRide.getCreatedAt()).isNotNull();
        assertThat(persistedRide.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
