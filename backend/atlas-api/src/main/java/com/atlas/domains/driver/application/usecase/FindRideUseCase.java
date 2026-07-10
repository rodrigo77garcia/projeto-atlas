package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.RideResponse;
import com.atlas.domains.driver.application.mapper.RideMapper;
import com.atlas.domains.driver.domain.entity.Ride;
import com.atlas.domains.driver.domain.exception.RideNotFoundException;
import com.atlas.domains.driver.domain.repository.RideRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindRideUseCase {

    private final RideRepository rideRepository;
    private final RideMapper rideMapper;

    public FindRideUseCase(
            RideRepository rideRepository,
            RideMapper rideMapper) {
        this.rideRepository = rideRepository;
        this.rideMapper = rideMapper;
    }

    @Transactional(readOnly = true)
    public RideResponse execute(UUID userUuid, UUID rideUuid) {
        Ride ride = rideRepository.findByUuidAndUserUuid(rideUuid, userUuid)
                .orElseThrow(() -> new RideNotFoundException("Ride was not found."));

        return rideMapper.toResponse(ride);
    }
}
