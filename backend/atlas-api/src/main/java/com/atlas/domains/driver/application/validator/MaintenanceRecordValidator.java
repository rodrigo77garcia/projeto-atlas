package com.atlas.domains.driver.application.validator;

import com.atlas.domains.driver.api.request.MaintenanceRecordRequest;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.exception.VehicleNotFoundException;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import com.atlas.platform.exception.ValidationException;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MaintenanceRecordValidator {

    private final VehicleRepository vehicleRepository;

    public MaintenanceRecordValidator(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public void validate(UUID userUuid, MaintenanceRecordRequest request) {
        validateVehicle(userUuid, request.vehicleUuid());
        validateNextServiceOdometer(request);
    }

    private void validateVehicle(UUID userUuid, UUID vehicleUuid) {
        Vehicle vehicle = vehicleRepository.findByUuidAndUserUuid(vehicleUuid, userUuid)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle was not found."));

        if (!Boolean.TRUE.equals(vehicle.getActive())) {
            throw new ValidationException("Inactive vehicles cannot receive maintenance records.");
        }
    }

    private void validateNextServiceOdometer(MaintenanceRecordRequest request) {
        if (request.nextServiceOdometerKm() != null
                && request.nextServiceOdometerKm().compareTo(request.odometerKm()) < 0) {
            throw new ValidationException("Maintenance nextServiceOdometerKm must be greater than or equal to odometerKm.");
        }
    }
}
