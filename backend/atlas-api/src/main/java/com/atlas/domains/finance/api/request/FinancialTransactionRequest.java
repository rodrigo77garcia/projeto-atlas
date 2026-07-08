package com.atlas.domains.finance.api.request;

import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FinancialTransactionRequest(
        @NotNull UUID categoryUuid,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal amount,
        @NotNull TransactionType type,
        @NotNull TransactionSource source,
        @NotNull Instant occurredAt,
        @Size(max = 255) String description) {
}
