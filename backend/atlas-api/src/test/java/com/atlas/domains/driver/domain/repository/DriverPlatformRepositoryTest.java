package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.DriverPlatform;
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
class DriverPlatformRepositoryTest {

    @Autowired
    private DriverPlatformRepository driverPlatformRepository;

    @Test
    void savesAndFindsDriverPlatformByUser() {
        UUID userUuid = UUID.randomUUID();
        DriverPlatform driverPlatform = driverPlatform(userUuid, "Uber", true);

        driverPlatformRepository.save(driverPlatform);

        assertThat(driverPlatformRepository.findByUuidAndUserUuid(driverPlatform.getUuid(), userUuid))
                .isPresent();
        assertThat(driverPlatformRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid))
                .hasSize(1);
        assertThat(driverPlatformRepository.existsByUserUuidAndNameIgnoreCase(userUuid, "uber"))
                .isTrue();
        assertThat(driverPlatformRepository.existsByUserUuidAndNameIgnoreCaseAndUuidNot(
                userUuid,
                "Uber",
                driverPlatform.getUuid()))
                .isFalse();
    }

    @Test
    void listsOnlyActiveDriverPlatformsByDefault() {
        UUID userUuid = UUID.randomUUID();
        DriverPlatform activePlatform = driverPlatform(userUuid, "Uber", true);
        DriverPlatform inactivePlatform = driverPlatform(userUuid, "99", false);

        driverPlatformRepository.save(activePlatform);
        driverPlatformRepository.save(inactivePlatform);

        assertThat(driverPlatformRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid))
                .extracting(DriverPlatform::getName)
                .containsExactly("Uber");
    }

    private DriverPlatform driverPlatform(UUID userUuid, String name, boolean active) {
        Instant now = Instant.now();
        DriverPlatform driverPlatform = new DriverPlatform();
        driverPlatform.setUuid(UUID.randomUUID());
        driverPlatform.setUserUuid(userUuid);
        driverPlatform.setName(name);
        driverPlatform.setActive(active);
        driverPlatform.setCreatedAt(now);
        driverPlatform.setUpdatedAt(now);
        return driverPlatform;
    }
}
