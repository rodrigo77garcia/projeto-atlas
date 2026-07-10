package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.domain.entity.Ride;
import com.atlas.domains.driver.domain.exception.RideNotFoundException;
import com.atlas.domains.driver.domain.repository.RideRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteRideUseCase {

    private final RideRepository rideRepository;

    public DeleteRideUseCase(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID rideUuid) {
        Ride ride = rideRepository.findByUuidAndUserUuid(rideUuid, userUuid)
                .orElseThrow(() -> new RideNotFoundException("Ride was not found."));

        ride.setActive(false);
        ride.setUpdatedAt(Instant.now());
        rideRepository.save(ride);
    }
}
