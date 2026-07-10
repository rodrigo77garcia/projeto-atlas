package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.VehicleResponse;
import com.atlas.domains.driver.application.mapper.VehicleMapper;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.exception.VehicleNotFoundException;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindVehicleUseCase {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;

    public FindVehicleUseCase(
            VehicleRepository vehicleRepository,
            VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional(readOnly = true)
    public VehicleResponse execute(UUID userUuid, UUID vehicleUuid) {
        Vehicle vehicle = vehicleRepository.findByUuidAndUserUuid(vehicleUuid, userUuid)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle was not found."));

        return vehicleMapper.toResponse(vehicle);
    }
}
