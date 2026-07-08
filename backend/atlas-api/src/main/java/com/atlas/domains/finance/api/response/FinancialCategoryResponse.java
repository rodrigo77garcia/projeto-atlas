package com.atlas.domains.finance.api.response;

import com.atlas.domains.finance.domain.model.CategoryType;
import java.time.Instant;
import java.util.UUID;

public record FinancialCategoryResponse(
        UUID uuid,
        String name,
        CategoryType type,
        String description,
        String icon,
        String color,
        Boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
