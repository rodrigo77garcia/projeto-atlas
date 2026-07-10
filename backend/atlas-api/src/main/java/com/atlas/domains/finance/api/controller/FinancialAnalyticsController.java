package com.atlas.domains.finance.api.controller;

import com.atlas.domains.finance.api.response.CategorySummaryResponse;
import com.atlas.domains.finance.api.response.FinancialSummaryResponse;
import com.atlas.domains.finance.api.response.MonthlySummaryResponse;
import com.atlas.domains.finance.application.usecase.GetCategorySummaryUseCase;
import com.atlas.domains.finance.application.usecase.GetFinancialSummaryUseCase;
import com.atlas.domains.finance.application.usecase.GetMonthlySummaryUseCase;
import com.atlas.platform.security.AuthenticatedUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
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
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public FinancialAnalyticsController(
            GetFinancialSummaryUseCase getFinancialSummaryUseCase,
            GetCategorySummaryUseCase getCategorySummaryUseCase,
            GetMonthlySummaryUseCase getMonthlySummaryUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.getFinancialSummaryUseCase = getFinancialSummaryUseCase;
        this.getCategorySummaryUseCase = getCategorySummaryUseCase;
        this.getMonthlySummaryUseCase = getMonthlySummaryUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @GetMapping
    @Operation(summary = "Get financial summary")
    public FinancialSummaryResponse summary() {
        return getFinancialSummaryUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }

    @GetMapping("/categories")
    @Operation(summary = "Get financial summary by category")
    public List<CategorySummaryResponse> categories() {
        return getCategorySummaryUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }

    @GetMapping("/monthly")
    @Operation(summary = "Get monthly financial summary")
    public List<MonthlySummaryResponse> monthly() {
        return getMonthlySummaryUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }
}
