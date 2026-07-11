package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.MaintenanceRecord;
import com.atlas.domains.driver.domain.model.MaintenanceType;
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
class MaintenanceRecordRepositoryTest {

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Test
    void savesAndFindsMaintenanceRecordByUser() {
        UUID userUuid = UUID.randomUUID();
        MaintenanceRecord maintenanceRecord = maintenanceRecord(userUuid, true);

        maintenanceRecordRepository.save(maintenanceRecord);

        assertThat(maintenanceRecordRepository.findByUuidAndUserUuid(maintenanceRecord.getUuid(), userUuid))
                .isPresent();
        assertThat(maintenanceRecordRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid))
                .hasSize(1);
    }

    @Test
    void listsOnlyActiveMaintenanceRecordsByDefault() {
        UUID userUuid = UUID.randomUUID();
        MaintenanceRecord activeMaintenanceRecord = maintenanceRecord(userUuid, true);
        MaintenanceRecord inactiveMaintenanceRecord = maintenanceRecord(userUuid, false);

        maintenanceRecordRepository.save(activeMaintenanceRecord);
        maintenanceRecordRepository.save(inactiveMaintenanceRecord);

        assertThat(maintenanceRecordRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid))
                .extracting(MaintenanceRecord::getUuid)
                .containsExactly(activeMaintenanceRecord.getUuid());
    }

    private MaintenanceRecord maintenanceRecord(UUID userUuid, boolean active) {
        Instant now = Instant.now();
        MaintenanceRecord maintenanceRecord = new MaintenanceRecord();
        maintenanceRecord.setUuid(UUID.randomUUID());
        maintenanceRecord.setUserUuid(userUuid);
        maintenanceRecord.setVehicleUuid(UUID.randomUUID());
        maintenanceRecord.setMaintenanceType(MaintenanceType.OIL_CHANGE);
        maintenanceRecord.setDescription("Oil change");
        maintenanceRecord.setAmount(new BigDecimal("180.00"));
        maintenanceRecord.setOdometerKm(new BigDecimal("30000.00"));
        maintenanceRecord.setOccurredAt(now);
        maintenanceRecord.setNextServiceOdometerKm(new BigDecimal("40000.00"));
        maintenanceRecord.setNextServiceDate(now.plusSeconds(7_776_000));
        maintenanceRecord.setWorkshop("Trusted Workshop");
        maintenanceRecord.setNotes("Repository maintenance");
        maintenanceRecord.setActive(active);
        maintenanceRecord.setCreatedAt(now);
        maintenanceRecord.setUpdatedAt(now);
        return maintenanceRecord;
    }
}
