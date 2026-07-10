package com.atlas.domains.driver.domain.entity;

import com.atlas.domains.driver.domain.exception.InvalidRideStatusTransitionException;
import com.atlas.domains.driver.domain.model.RideStatus;
import com.atlas.platform.exception.ValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ride", schema = "atlas")
public class Ride {

    @Id
    @Column(nullable = false)
    private UUID uuid;

    @Column(nullable = false)
    private UUID userUuid;

    @Column(nullable = false)
    private UUID vehicleUuid;

    @Column(nullable = false)
    private UUID platformUuid;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant finishedAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal distanceKm;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal grossAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tipsAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tollAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RideStatus status;

    @Column(length = 255)
    private String notes;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    public void complete(
            Instant finishedAt,
            BigDecimal distanceKm,
            BigDecimal grossAmount,
            BigDecimal tipsAmount,
            BigDecimal tollAmount) {
        if (status != RideStatus.STARTED) {
            throw new InvalidRideStatusTransitionException("Only started rides can be completed.");
        }
        validateFinishedAt(finishedAt);

        this.finishedAt = finishedAt;
        this.distanceKm = distanceKm;
        this.grossAmount = grossAmount;
        this.tipsAmount = tipsAmount;
        this.tollAmount = tollAmount;
        this.status = RideStatus.COMPLETED;
    }

    public void cancel() {
        if (status != RideStatus.STARTED) {
            throw new InvalidRideStatusTransitionException("Only started rides can be cancelled.");
        }
        this.status = RideStatus.CANCELLED;
    }

    private void validateFinishedAt(Instant finishedAt) {
        if (finishedAt == null) {
            throw new ValidationException("Completed rides must have a finishedAt value.");
        }
        if (!finishedAt.isAfter(startedAt)) {
            throw new ValidationException("Ride finishedAt must be after startedAt.");
        }
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(UUID userUuid) {
        this.userUuid = userUuid;
    }

    public UUID getVehicleUuid() {
        return vehicleUuid;
    }

    public void setVehicleUuid(UUID vehicleUuid) {
        this.vehicleUuid = vehicleUuid;
    }

    public UUID getPlatformUuid() {
        return platformUuid;
    }

    public void setPlatformUuid(UUID platformUuid) {
        this.platformUuid = platformUuid;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(BigDecimal distanceKm) {
        this.distanceKm = distanceKm;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public void setGrossAmount(BigDecimal grossAmount) {
        this.grossAmount = grossAmount;
    }

    public BigDecimal getTipsAmount() {
        return tipsAmount;
    }

    public void setTipsAmount(BigDecimal tipsAmount) {
        this.tipsAmount = tipsAmount;
    }

    public BigDecimal getTollAmount() {
        return tollAmount;
    }

    public void setTollAmount(BigDecimal tollAmount) {
        this.tollAmount = tollAmount;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
