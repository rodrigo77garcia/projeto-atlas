package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.VehicleRequest;
import com.atlas.domains.driver.api.response.VehicleResponse;
import com.atlas.domains.driver.application.mapper.VehicleMapper;
import com.atlas.domains.driver.application.validator.VehicleValidator;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateVehicleUseCase {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final VehicleValidator vehicleValidator;

    public CreateVehicleUseCase(
            VehicleRepository vehicleRepository,
            VehicleMapper vehicleMapper,
            VehicleValidator vehicleValidator) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
        this.vehicleValidator = vehicleValidator;
    }

    @Transactional
    public VehicleResponse execute(UUID userUuid, VehicleRequest request) {
        vehicleValidator.validateCreate(userUuid, request);

        Instant now = Instant.now();
        Vehicle vehicle = vehicleMapper.toEntity(request);
        vehicle.setUuid(UUID.randomUUID());
        vehicle.setUserUuid(userUuid);
        vehicle.setActive(true);
        vehicle.setCreatedAt(now);
        vehicle.setUpdatedAt(now);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(savedVehicle);
    }
}
