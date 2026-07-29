package com.atlas.domains.finance.api.response;

import com.atlas.domains.finance.domain.model.AccountType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FinancialAccountResponse(UUID uuid, String name, AccountType type, String currency,
        BigDecimal initialBalance, BigDecimal currentBalance, Boolean active,
        Instant createdAt, Instant updatedAt) { }
