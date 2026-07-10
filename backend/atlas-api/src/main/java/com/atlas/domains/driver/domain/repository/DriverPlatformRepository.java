package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.DriverPlatform;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverPlatformRepository extends JpaRepository<DriverPlatform, UUID> {

    Optional<DriverPlatform> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    List<DriverPlatform> findByUserUuidAndActiveTrueOrderByNameAsc(UUID userUuid);

    boolean existsByUserUuidAndNameIgnoreCase(UUID userUuid, String name);

    boolean existsByUserUuidAndNameIgnoreCaseAndUuidNot(UUID userUuid, String name, UUID uuid);
}
