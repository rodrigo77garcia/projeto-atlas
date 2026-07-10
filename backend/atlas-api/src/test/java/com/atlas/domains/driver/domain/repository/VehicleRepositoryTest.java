package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.model.FuelType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
class VehicleRepositoryTest {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Test
    void savesAndFindsVehicleByUser() {
        UUID userUuid = UUID.randomUUID();
        Vehicle vehicle = vehicle(userUuid, "Work Car", "ABC1D23", true);

        vehicleRepository.save(vehicle);

        assertThat(vehicleRepository.findByUuidAndUserUuid(vehicle.getUuid(), userUuid))
                .isPresent();
        assertThat(vehicleRepository.findByUserUuidAndActiveTrueOrderByNicknameAsc(userUuid))
                .hasSize(1);
        assertThat(vehicleRepository.existsByUserUuidAndPlateIgnoreCase(userUuid, "abc1d23"))
                .isTrue();
        assertThat(vehicleRepository.existsByUserUuidAndPlateIgnoreCaseAndUuidNot(
                userUuid,
                "ABC1D23",
                vehicle.getUuid()))
                .isFalse();
    }

    @Test
    void listsOnlyActiveVehiclesByDefault() {
        UUID userUuid = UUID.randomUUID();
        Vehicle activeVehicle = vehicle(userUuid, "Active Car", "AAA1A11", true);
        Vehicle inactiveVehicle = vehicle(userUuid, "Inactive Car", "BBB2B22", false);

        vehicleRepository.save(activeVehicle);
        vehicleRepository.save(inactiveVehicle);

        assertThat(vehicleRepository.findByUserUuidAndActiveTrueOrderByNicknameAsc(userUuid))
                .extracting(Vehicle::getNickname)
                .containsExactly("Active Car");
    }

    private Vehicle vehicle(UUID userUuid, String nickname, String plate, boolean active) {
        Instant now = Instant.now();
        Vehicle vehicle = new Vehicle();
        vehicle.setUuid(UUID.randomUUID());
        vehicle.setUserUuid(userUuid);
        vehicle.setNickname(nickname);
        vehicle.setPlate(plate);
        vehicle.setBrand("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setManufactureYear(2020);
        vehicle.setModelYear(2021);
        vehicle.setFuelType(FuelType.FLEX);
        vehicle.setAverageConsumptionKmPerLiter(new BigDecimal("10.50"));
        vehicle.setActive(active);
        vehicle.setCreatedAt(now);
        vehicle.setUpdatedAt(now);
        return vehicle;
    }
}
