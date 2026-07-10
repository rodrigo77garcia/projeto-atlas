package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.FuelRecord;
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
class FuelRecordRepositoryTest {

    @Autowired
    private FuelRecordRepository fuelRecordRepository;

    @Test
    void savesAndFindsFuelRecordByUser() {
        UUID userUuid = UUID.randomUUID();
        FuelRecord fuelRecord = fuelRecord(userUuid, true);

        fuelRecordRepository.save(fuelRecord);

        assertThat(fuelRecordRepository.findByUuidAndUserUuid(fuelRecord.getUuid(), userUuid))
                .isPresent();
        assertThat(fuelRecordRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid))
                .hasSize(1);
    }

    @Test
    void listsOnlyActiveFuelRecordsByDefault() {
        UUID userUuid = UUID.randomUUID();
        FuelRecord activeFuelRecord = fuelRecord(userUuid, true);
        FuelRecord inactiveFuelRecord = fuelRecord(userUuid, false);

        fuelRecordRepository.save(activeFuelRecord);
        fuelRecordRepository.save(inactiveFuelRecord);

        assertThat(fuelRecordRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid))
                .extracting(FuelRecord::getUuid)
                .containsExactly(activeFuelRecord.getUuid());
    }

    private FuelRecord fuelRecord(UUID userUuid, boolean active) {
        Instant now = Instant.now();
        FuelRecord fuelRecord = new FuelRecord();
        fuelRecord.setUuid(UUID.randomUUID());
        fuelRecord.setUserUuid(userUuid);
        fuelRecord.setVehicleUuid(UUID.randomUUID());
        fuelRecord.setLiters(new BigDecimal("40.000"));
        fuelRecord.setPricePerLiter(new BigDecimal("5.500"));
        fuelRecord.setTotalAmount(new BigDecimal("220.00"));
        fuelRecord.setOdometerKm(new BigDecimal("30000.00"));
        fuelRecord.setOccurredAt(now);
        fuelRecord.setFullTank(true);
        fuelRecord.setNotes("Repository fuel");
        fuelRecord.setActive(active);
        fuelRecord.setCreatedAt(now);
        fuelRecord.setUpdatedAt(now);
        return fuelRecord;
    }
}
