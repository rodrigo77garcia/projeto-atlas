package com.atlas.domains.finance.domain.entity;

import com.atlas.domains.finance.domain.model.AccountType;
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
@Table(name = "financial_account", schema = "atlas")
public class FinancialAccount {
    @Id private UUID uuid;
    @Column(nullable = false) private UUID userUuid;
    @Column(nullable = false, length = 100) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private AccountType type;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal initialBalance;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal currentBalance;
    @Column(nullable = false) private Boolean active;
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    public UUID getUuid() { return uuid; } public void setUuid(UUID v) { uuid=v; }
    public UUID getUserUuid() { return userUuid; } public void setUserUuid(UUID v) { userUuid=v; }
    public String getName() { return name; } public void setName(String v) { name=v; }
    public AccountType getType() { return type; } public void setType(AccountType v) { type=v; }
    public String getCurrency() { return currency; } public void setCurrency(String v) { currency=v; }
    public BigDecimal getInitialBalance() { return initialBalance; } public void setInitialBalance(BigDecimal v) { initialBalance=v; }
    public BigDecimal getCurrentBalance() { return currentBalance; } public void setCurrentBalance(BigDecimal v) { currentBalance=v; }
    public Boolean getActive() { return active; } public void setActive(Boolean v) { active=v; }
    public Instant getCreatedAt() { return createdAt; } public void setCreatedAt(Instant v) { createdAt=v; }
    public Instant getUpdatedAt() { return updatedAt; } public void setUpdatedAt(Instant v) { updatedAt=v; }
}
