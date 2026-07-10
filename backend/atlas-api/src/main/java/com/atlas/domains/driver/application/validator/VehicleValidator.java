package com.atlas.domains.driver.application.validator;

import com.atlas.domains.driver.api.request.VehicleRequest;
import com.atlas.domains.driver.domain.exception.VehicleAlreadyExistsException;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import com.atlas.platform.exception.ValidationException;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class VehicleValidator {

    private final VehicleRepository vehicleRepository;

    public VehicleValidator(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public void validateCreate(UUID userUuid, VehicleRequest request) {
        validateModelYear(request);
        validatePlateIsUnique(userUuid, request);
    }

    public void validateUpdate(UUID userUuid, UUID vehicleUuid, VehicleRequest request) {
        validateModelYear(request);
        validatePlateIsUnique(userUuid, vehicleUuid, request);
    }

    private void validateModelYear(VehicleRequest request) {
        if (request.modelYear() < request.manufactureYear()) {
            throw new ValidationException("Vehicle model year must be greater than or equal to manufacture year.");
        }
    }

    private void validatePlateIsUnique(UUID userUuid, VehicleRequest request) {
        if (hasPlate(request) && vehicleRepository.existsByUserUuidAndPlateIgnoreCase(userUuid, request.plate())) {
            throw new VehicleAlreadyExistsException("A vehicle with this plate already exists.");
        }
    }

    private void validatePlateIsUnique(UUID userUuid, UUID vehicleUuid, VehicleRequest request) {
        if (hasPlate(request) && vehicleRepository.existsByUserUuidAndPlateIgnoreCaseAndUuidNot(
                userUuid,
                request.plate(),
                vehicleUuid)) {
            throw new VehicleAlreadyExistsException("A vehicle with this plate already exists.");
        }
    }

    private boolean hasPlate(VehicleRequest request) {
        return request.plate() != null && !request.plate().isBlank();
    }
}
