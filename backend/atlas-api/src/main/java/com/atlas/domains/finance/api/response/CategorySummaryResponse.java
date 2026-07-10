package com.atlas.domains.finance.api.response;

import com.atlas.domains.finance.domain.model.CategoryType;
import java.math.BigDecimal;
import java.util.UUID;

public record CategorySummaryResponse(
        UUID categoryUuid,
        String categoryName,
        CategoryType categoryType,
        BigDecimal amount) {
}
