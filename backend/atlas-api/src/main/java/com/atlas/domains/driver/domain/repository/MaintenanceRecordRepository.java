package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, UUID> {

    Optional<MaintenanceRecord> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    List<MaintenanceRecord> findByUserUuidAndActiveTrueOrderByOccurredAtDesc(UUID userUuid);
}
