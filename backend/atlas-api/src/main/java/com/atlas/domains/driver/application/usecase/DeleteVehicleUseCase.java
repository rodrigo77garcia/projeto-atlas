package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.exception.VehicleNotFoundException;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteVehicleUseCase {

    private final VehicleRepository vehicleRepository;

    public DeleteVehicleUseCase(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID vehicleUuid) {
        Vehicle vehicle = vehicleRepository.findByUuidAndUserUuid(vehicleUuid, userUuid)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle was not found."));

        vehicle.setActive(false);
        vehicle.setUpdatedAt(Instant.now());
        vehicleRepository.save(vehicle);
    }
}
