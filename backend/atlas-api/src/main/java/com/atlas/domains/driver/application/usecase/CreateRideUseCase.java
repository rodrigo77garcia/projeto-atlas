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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateRideUseCase {

    private final RideRepository rideRepository;
    private final RideMapper rideMapper;
    private final RideValidator rideValidator;

    public CreateRideUseCase(
            RideRepository rideRepository,
            RideMapper rideMapper,
            RideValidator rideValidator) {
        this.rideRepository = rideRepository;
        this.rideMapper = rideMapper;
        this.rideValidator = rideValidator;
    }

    @Transactional
    public RideResponse execute(UUID userUuid, RideRequest request) {
        RideRequest normalizedRequest = normalize(request);
        rideValidator.validateCreate(userUuid, normalizedRequest);

        Instant now = Instant.now();
        Ride ride = rideMapper.toEntity(normalizedRequest);
        ride.setUuid(UUID.randomUUID());
        ride.setUserUuid(userUuid);
        ride.setStatus(RideStatus.STARTED);
        ride.setActive(true);
        ride.setCreatedAt(now);
        ride.setUpdatedAt(now);

        Ride savedRide = rideRepository.save(ride);
        return rideMapper.toResponse(savedRide);
    }

    private RideRequest normalize(RideRequest request) {
        return new RideRequest(
                request.vehicleUuid(),
                request.platformUuid(),
                request.startedAt(),
                request.finishedAt(),
                zeroIfNull(request.distanceKm()),
                zeroIfNull(request.grossAmount()),
                zeroIfNull(request.tipsAmount()),
                zeroIfNull(request.tollAmount()),
                request.notes());
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
