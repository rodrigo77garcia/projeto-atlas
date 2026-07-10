package com.atlas.domains.driver.application.validator;

import com.atlas.domains.driver.api.request.FuelRecordRequest;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.exception.VehicleNotFoundException;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import com.atlas.platform.exception.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class FuelRecordValidator {

    private static final BigDecimal MONEY_TOLERANCE = new BigDecimal("0.01");

    private final VehicleRepository vehicleRepository;

    public FuelRecordValidator(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public void validate(UUID userUuid, FuelRecordRequest request) {
        validateVehicle(userUuid, request.vehicleUuid());
        validateTotalAmount(request);
    }

    private void validateVehicle(UUID userUuid, UUID vehicleUuid) {
        Vehicle vehicle = vehicleRepository.findByUuidAndUserUuid(vehicleUuid, userUuid)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle was not found."));

        if (!Boolean.TRUE.equals(vehicle.getActive())) {
            throw new ValidationException("Inactive vehicles cannot receive fuel records.");
        }
    }

    private void validateTotalAmount(FuelRecordRequest request) {
        BigDecimal expectedTotal = request.liters()
                .multiply(request.pricePerLiter())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal difference = expectedTotal.subtract(request.totalAmount()).abs();

        if (difference.compareTo(MONEY_TOLERANCE) > 0) {
            throw new ValidationException("Fuel totalAmount must match liters multiplied by pricePerLiter.");
        }
    }
}
