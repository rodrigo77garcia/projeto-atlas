package com.atlas.domains.finance.api.response;

import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FinancialTransactionResponse(
        UUID uuid,
        UUID categoryUuid,
        BigDecimal amount,
        TransactionType type,
        TransactionSource source,
        Instant occurredAt,
        String description,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
