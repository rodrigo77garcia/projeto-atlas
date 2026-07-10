package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.FuelRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuelRecordRepository extends JpaRepository<FuelRecord, UUID> {

    Optional<FuelRecord> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    List<FuelRecord> findByUserUuidAndActiveTrueOrderByOccurredAtDesc(UUID userUuid);
}
