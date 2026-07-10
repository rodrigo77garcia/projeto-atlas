package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.VehicleRequest;
import com.atlas.domains.driver.api.response.VehicleResponse;
import com.atlas.domains.driver.application.mapper.VehicleMapper;
import com.atlas.domains.driver.application.validator.VehicleValidator;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.exception.VehicleNotFoundException;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateVehicleUseCase {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final VehicleValidator vehicleValidator;

    public UpdateVehicleUseCase(
            VehicleRepository vehicleRepository,
            VehicleMapper vehicleMapper,
            VehicleValidator vehicleValidator) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
        this.vehicleValidator = vehicleValidator;
    }

    @Transactional
    public VehicleResponse execute(UUID userUuid, UUID vehicleUuid, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findByUuidAndUserUuid(vehicleUuid, userUuid)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle was not found."));

        vehicleValidator.validateUpdate(userUuid, vehicleUuid, request);

        vehicleMapper.updateEntity(request, vehicle);
        vehicle.setUpdatedAt(Instant.now());

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(savedVehicle);
    }
}
