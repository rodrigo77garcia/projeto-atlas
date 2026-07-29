package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.DriverProfile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverProfileRepository extends JpaRepository<DriverProfile, UUID> {
    Optional<DriverProfile> findByUserUuid(UUID userUuid);
}
