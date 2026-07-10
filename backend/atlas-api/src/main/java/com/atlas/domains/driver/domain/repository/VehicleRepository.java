package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {

    Optional<Vehicle> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    List<Vehicle> findByUserUuidAndActiveTrueOrderByNicknameAsc(UUID userUuid);

    boolean existsByUserUuidAndPlateIgnoreCase(UUID userUuid, String plate);

    boolean existsByUserUuidAndPlateIgnoreCaseAndUuidNot(UUID userUuid, String plate, UUID uuid);
}
