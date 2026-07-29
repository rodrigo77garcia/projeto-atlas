package com.atlas.domains.finance.api.request;

import com.atlas.domains.finance.domain.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record FinancialAccountRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull AccountType type,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotNull BigDecimal initialBalance,
        @NotNull BigDecimal currentBalance) { }
