package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.RideResponse;
import com.atlas.domains.driver.application.mapper.RideMapper;
import com.atlas.domains.driver.domain.repository.RideRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListRidesUseCase {

    private final RideRepository rideRepository;
    private final RideMapper rideMapper;

    public ListRidesUseCase(
            RideRepository rideRepository,
            RideMapper rideMapper) {
        this.rideRepository = rideRepository;
        this.rideMapper = rideMapper;
    }

    @Transactional(readOnly = true)
    public List<RideResponse> execute(UUID userUuid) {
        return rideRepository.findByUserUuidAndActiveTrueOrderByStartedAtDesc(userUuid)
                .stream()
                .map(rideMapper::toResponse)
                .toList();
    }
}
