package com.atlas.domains.finance.api.response;

import java.math.BigDecimal;

public record MonthlySummaryResponse(
        String month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal netBalance) {
}
