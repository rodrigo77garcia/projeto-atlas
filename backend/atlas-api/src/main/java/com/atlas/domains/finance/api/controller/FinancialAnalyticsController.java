package com.atlas.domains.finance.api.controller;

import com.atlas.domains.finance.api.response.CategorySummaryResponse;
import com.atlas.domains.finance.api.response.FinancialSummaryResponse;
import com.atlas.domains.finance.api.response.MonthlySummaryResponse;
import com.atlas.domains.finance.application.usecase.GetCategorySummaryUseCase;
import com.atlas.domains.finance.application.usecase.GetFinancialSummaryUseCase;
import com.atlas.domains.finance.application.usecase.GetMonthlySummaryUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/finance/summary")
@Tag(name = "Financial Analytics")
@SecurityRequirement(name = "bearerAuth")
public class FinancialAnalyticsController {

    private final GetFinancialSummaryUseCase getFinancialSummaryUseCase;
    private final GetCategorySummaryUseCase getCategorySummaryUseCase;
    private final GetMonthlySummaryUseCase getMonthlySummaryUseCase;

    public FinancialAnalyticsController(
            GetFinancialSummaryUseCase getFinancialSummaryUseCase,
            GetCategorySummaryUseCase getCategorySummaryUseCase,
            GetMonthlySummaryUseCase getMonthlySummaryUseCase) {
        this.getFinancialSummaryUseCase = getFinancialSummaryUseCase;
        this.getCategorySummaryUseCase = getCategorySummaryUseCase;
        this.getMonthlySummaryUseCase = getMonthlySummaryUseCase;
    }

    @GetMapping
    @Operation(summary = "Get financial summary")
    public FinancialSummaryResponse summary(Authentication authentication) {
        return getFinancialSummaryUseCase.execute(authenticatedUserUuid(authentication));
    }

    @GetMapping("/categories")
    @Operation(summary = "Get financial summary by category")
    public List<CategorySummaryResponse> categories(Authentication authentication) {
        return getCategorySummaryUseCase.execute(authenticatedUserUuid(authentication));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Get monthly financial summary")
    public List<MonthlySummaryResponse> monthly(Authentication authentication) {
        return getMonthlySummaryUseCase.execute(authenticatedUserUuid(authentication));
    }

    private UUID authenticatedUserUuid(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
