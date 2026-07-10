package com.atlas.domains.driver.domain.repository;

import com.atlas.domains.driver.domain.entity.Ride;
import com.atlas.domains.driver.domain.model.RideStatus;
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
class RideRepositoryTest {

    @Autowired
    private RideRepository rideRepository;

    @Test
    void savesAndFindsRideByUser() {
        UUID userUuid = UUID.randomUUID();
        Ride ride = ride(userUuid, true);

        rideRepository.save(ride);

        assertThat(rideRepository.findByUuidAndUserUuid(ride.getUuid(), userUuid))
                .isPresent();
        assertThat(rideRepository.findByUserUuidAndActiveTrueOrderByStartedAtDesc(userUuid))
                .hasSize(1);
    }

    @Test
    void listsOnlyActiveRidesByDefault() {
        UUID userUuid = UUID.randomUUID();
        Ride activeRide = ride(userUuid, true);
        Ride inactiveRide = ride(userUuid, false);

        rideRepository.save(activeRide);
        rideRepository.save(inactiveRide);

        assertThat(rideRepository.findByUserUuidAndActiveTrueOrderByStartedAtDesc(userUuid))
                .extracting(Ride::getUuid)
                .containsExactly(activeRide.getUuid());
    }

    private Ride ride(UUID userUuid, boolean active) {
        Instant now = Instant.now();
        Ride ride = new Ride();
        ride.setUuid(UUID.randomUUID());
        ride.setUserUuid(userUuid);
        ride.setVehicleUuid(UUID.randomUUID());
        ride.setPlatformUuid(UUID.randomUUID());
        ride.setStartedAt(now);
        ride.setDistanceKm(new BigDecimal("10.00"));
        ride.setGrossAmount(new BigDecimal("50.00"));
        ride.setTipsAmount(BigDecimal.ZERO);
        ride.setTollAmount(BigDecimal.ZERO);
        ride.setStatus(RideStatus.STARTED);
        ride.setNotes("Repository ride");
        ride.setActive(active);
        ride.setCreatedAt(now);
        ride.setUpdatedAt(now);
        return ride;
    }
}
