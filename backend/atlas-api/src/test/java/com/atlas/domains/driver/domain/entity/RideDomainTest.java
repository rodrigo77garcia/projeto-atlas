package com.atlas.domains.driver.domain.entity;

import com.atlas.domains.driver.domain.exception.InvalidRideStatusTransitionException;
import com.atlas.domains.driver.domain.model.RideStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RideDomainTest {

    @Test
    void completesStartedRide() {
        Ride ride = ride(RideStatus.STARTED);
        Instant finishedAt = ride.getStartedAt().plusSeconds(900);

        ride.complete(
                finishedAt,
                new BigDecimal("12.50"),
                new BigDecimal("45.00"),
                new BigDecimal("5.00"),
                BigDecimal.ZERO);

        assertThat(ride.getStatus()).isEqualTo(RideStatus.COMPLETED);
        assertThat(ride.getFinishedAt()).isEqualTo(finishedAt);
        assertThat(ride.getDistanceKm()).isEqualByComparingTo("12.50");
        assertThat(ride.getGrossAmount()).isEqualByComparingTo("45.00");
    }

    @Test
    void cancelsStartedRideAndPreservesOperationalValues() {
        Ride ride = ride(RideStatus.STARTED);
        ride.setDistanceKm(new BigDecimal("8.75"));
        ride.setGrossAmount(new BigDecimal("32.00"));
        ride.setTipsAmount(new BigDecimal("4.00"));
        ride.setTollAmount(new BigDecimal("1.50"));

        ride.cancel();

        assertThat(ride.getStatus()).isEqualTo(RideStatus.CANCELLED);
        assertThat(ride.getDistanceKm()).isEqualByComparingTo("8.75");
        assertThat(ride.getGrossAmount()).isEqualByComparingTo("32.00");
        assertThat(ride.getTipsAmount()).isEqualByComparingTo("4.00");
        assertThat(ride.getTollAmount()).isEqualByComparingTo("1.50");
    }

    @Test
    void doesNotCompleteCancelledRide() {
        Ride ride = ride(RideStatus.CANCELLED);

        assertThatThrownBy(() -> ride.complete(
                ride.getStartedAt().plusSeconds(900),
                BigDecimal.ONE,
                BigDecimal.ONE,
                BigDecimal.ZERO,
                BigDecimal.ZERO))
                .isInstanceOf(InvalidRideStatusTransitionException.class);
    }

    @Test
    void doesNotCancelCompletedRide() {
        Ride ride = ride(RideStatus.COMPLETED);

        assertThatThrownBy(ride::cancel)
                .isInstanceOf(InvalidRideStatusTransitionException.class);
    }

    private Ride ride(RideStatus status) {
        Instant now = Instant.now();
        Ride ride = new Ride();
        ride.setUuid(UUID.randomUUID());
        ride.setUserUuid(UUID.randomUUID());
        ride.setVehicleUuid(UUID.randomUUID());
        ride.setPlatformUuid(UUID.randomUUID());
        ride.setStartedAt(now);
        ride.setDistanceKm(BigDecimal.ZERO);
        ride.setGrossAmount(BigDecimal.ZERO);
        ride.setTipsAmount(BigDecimal.ZERO);
        ride.setTollAmount(BigDecimal.ZERO);
        ride.setStatus(status);
        ride.setActive(true);
        ride.setCreatedAt(now);
        ride.setUpdatedAt(now);
        if (status == RideStatus.COMPLETED) {
            ride.setFinishedAt(now.plusSeconds(600));
        }
        return ride;
    }
}
