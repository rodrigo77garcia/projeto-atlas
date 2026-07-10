package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.Ride;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RideRepository extends JpaRepository<Ride, UUID> {

    Optional<Ride> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    List<Ride> findByUserUuidAndActiveTrueOrderByStartedAtDesc(UUID userUuid);
}
