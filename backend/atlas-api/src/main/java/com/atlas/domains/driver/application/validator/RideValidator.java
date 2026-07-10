package com.atlas.domains.driver.application.validator;

import com.atlas.domains.driver.api.request.CompleteRideRequest;
import com.atlas.domains.driver.api.request.RideRequest;
import com.atlas.domains.driver.domain.entity.DriverPlatform;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.exception.DriverPlatformNotFoundException;
import com.atlas.domains.driver.domain.exception.VehicleNotFoundException;
import com.atlas.domains.driver.domain.repository.DriverPlatformRepository;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import com.atlas.platform.exception.ValidationException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class RideValidator {

    private final VehicleRepository vehicleRepository;
    private final DriverPlatformRepository driverPlatformRepository;

    public RideValidator(
            VehicleRepository vehicleRepository,
            DriverPlatformRepository driverPlatformRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverPlatformRepository = driverPlatformRepository;
    }

    public void validateCreate(UUID userUuid, RideRequest request) {
        validateVehicle(userUuid, request.vehicleUuid());
        validatePlatform(userUuid, request.platformUuid());
        validatePeriod(request.startedAt(), request.finishedAt());
    }

    public void validateUpdate(UUID userUuid, RideRequest request) {
        validateVehicle(userUuid, request.vehicleUuid());
        validatePlatform(userUuid, request.platformUuid());
        validatePeriod(request.startedAt(), request.finishedAt());
    }

    public void validateComplete(Instant startedAt, CompleteRideRequest request) {
        validatePeriod(startedAt, request.finishedAt());
    }

    private void validateVehicle(UUID userUuid, UUID vehicleUuid) {
        Vehicle vehicle = vehicleRepository.findByUuidAndUserUuid(vehicleUuid, userUuid)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle was not found."));

        if (!Boolean.TRUE.equals(vehicle.getActive())) {
            throw new ValidationException("Inactive vehicles cannot receive rides.");
        }
    }

    private void validatePlatform(UUID userUuid, UUID platformUuid) {
        DriverPlatform driverPlatform = driverPlatformRepository.findByUuidAndUserUuid(platformUuid, userUuid)
                .orElseThrow(() -> new DriverPlatformNotFoundException("Driver platform was not found."));

        if (!Boolean.TRUE.equals(driverPlatform.getActive())) {
            throw new ValidationException("Inactive driver platforms cannot receive rides.");
        }
    }

    private void validatePeriod(Instant startedAt, Instant finishedAt) {
        if (finishedAt != null && !finishedAt.isAfter(startedAt)) {
            throw new ValidationException("Ride finishedAt must be after startedAt.");
        }
    }
}
