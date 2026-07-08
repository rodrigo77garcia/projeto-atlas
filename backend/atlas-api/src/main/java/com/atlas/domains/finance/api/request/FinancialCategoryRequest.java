package com.atlas.domains.finance.api.request;

import com.atlas.domains.finance.domain.model.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FinancialCategoryRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull CategoryType type,
        String description,
        String icon,
        String color) {
}
