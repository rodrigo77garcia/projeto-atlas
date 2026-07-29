package com.atlas.domains.driver.domain.entity;

import com.atlas.domains.driver.domain.model.WorkMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "driver_profile", schema = "atlas")
public class DriverProfile {
    @Id private UUID uuid;
    @Column(nullable = false, unique = true) private UUID userUuid;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private WorkMode workMode;
    @Column(nullable = false) private Integer weeklyHours;
    @Column(length = 120) private String city;
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    public UUID getUuid() { return uuid; } public void setUuid(UUID value) { uuid = value; }
    public UUID getUserUuid() { return userUuid; } public void setUserUuid(UUID value) { userUuid = value; }
    public WorkMode getWorkMode() { return workMode; } public void setWorkMode(WorkMode value) { workMode = value; }
    public Integer getWeeklyHours() { return weeklyHours; } public void setWeeklyHours(Integer value) { weeklyHours = value; }
    public String getCity() { return city; } public void setCity(String value) { city = value; }
    public Instant getCreatedAt() { return createdAt; } public void setCreatedAt(Instant value) { createdAt = value; }
    public Instant getUpdatedAt() { return updatedAt; } public void setUpdatedAt(Instant value) { updatedAt = value; }
}
