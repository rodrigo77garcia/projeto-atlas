package com.atlas.domains.driver.domain.entity;

import com.atlas.domains.driver.domain.model.MaintenanceType;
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
@Table(name = "maintenance_record", schema = "atlas")
public class MaintenanceRecord {

    @Id
    @Column(nullable = false)
    private UUID uuid;

    @Column(nullable = false)
    private UUID userUuid;

    @Column(nullable = false)
    private UUID vehicleUuid;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MaintenanceType maintenanceType;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal odometerKm;

    @Column(nullable = false)
    private Instant occurredAt;

    @Column(precision = 12, scale = 2)
    private BigDecimal nextServiceOdometerKm;

    private Instant nextServiceDate;

    @Column(length = 100)
    private String workshop;

    @Column(length = 255)
    private String notes;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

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

    public MaintenanceType getMaintenanceType() {
        return maintenanceType;
    }

    public void setMaintenanceType(MaintenanceType maintenanceType) {
        this.maintenanceType = maintenanceType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getOdometerKm() {
        return odometerKm;
    }

    public void setOdometerKm(BigDecimal odometerKm) {
        this.odometerKm = odometerKm;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public BigDecimal getNextServiceOdometerKm() {
        return nextServiceOdometerKm;
    }

    public void setNextServiceOdometerKm(BigDecimal nextServiceOdometerKm) {
        this.nextServiceOdometerKm = nextServiceOdometerKm;
    }

    public Instant getNextServiceDate() {
        return nextServiceDate;
    }

    public void setNextServiceDate(Instant nextServiceDate) {
        this.nextServiceDate = nextServiceDate;
    }

    public String getWorkshop() {
        return workshop;
    }

    public void setWorkshop(String workshop) {
        this.workshop = workshop;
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
