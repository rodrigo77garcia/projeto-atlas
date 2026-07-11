package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.CompleteRideRequest;
import com.atlas.domains.driver.api.response.RideResponse;
import com.atlas.domains.driver.application.event.RideCompletedEvent;
import com.atlas.domains.driver.application.mapper.RideMapper;
import com.atlas.domains.driver.application.validator.RideValidator;
import com.atlas.domains.driver.domain.entity.Ride;
import com.atlas.domains.driver.domain.exception.RideNotFoundException;
import com.atlas.domains.driver.domain.repository.RideRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompleteRideUseCase {

    private final RideRepository rideRepository;
    private final RideMapper rideMapper;
    private final RideValidator rideValidator;
    private final ApplicationEventPublisher applicationEventPublisher;

    public CompleteRideUseCase(
            RideRepository rideRepository,
            RideMapper rideMapper,
            RideValidator rideValidator,
            ApplicationEventPublisher applicationEventPublisher) {
        this.rideRepository = rideRepository;
        this.rideMapper = rideMapper;
        this.rideValidator = rideValidator;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public RideResponse execute(UUID userUuid, UUID rideUuid, CompleteRideRequest request) {
        Ride ride = rideRepository.findByUuidAndUserUuid(rideUuid, userUuid)
                .orElseThrow(() -> new RideNotFoundException("Ride was not found."));

        rideValidator.validateComplete(ride.getStartedAt(), request);
        ride.complete(
                request.finishedAt(),
                request.distanceKm(),
                request.grossAmount(),
                request.tipsAmount(),
                request.tollAmount());
        ride.setUpdatedAt(Instant.now());

        Ride savedRide = rideRepository.save(ride);
        applicationEventPublisher.publishEvent(new RideCompletedEvent(
                UUID.randomUUID(),
                savedRide.getUserUuid(),
                savedRide.getUuid(),
                savedRide.getVehicleUuid(),
                savedRide.getPlatformUuid(),
                savedRide.getGrossAmount(),
                savedRide.getTipsAmount(),
                savedRide.getFinishedAt()));
        return rideMapper.toResponse(savedRide);
    }
}
