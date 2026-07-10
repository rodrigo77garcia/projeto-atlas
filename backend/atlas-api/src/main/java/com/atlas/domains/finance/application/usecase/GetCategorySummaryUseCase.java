package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.CategorySummaryResponse;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetCategorySummaryUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;

    public GetCategorySummaryUseCase(FinancialTransactionRepository financialTransactionRepository) {
        this.financialTransactionRepository = financialTransactionRepository;
    }

    @Transactional(readOnly = true)
    public List<CategorySummaryResponse> execute(UUID userUuid) {
        return financialTransactionRepository.summarizeCategoriesByUserUuid(userUuid)
                .stream()
                .map(summary -> new CategorySummaryResponse(
                        summary.getCategoryUuid(),
                        summary.getCategoryName(),
                        CategoryType.valueOf(summary.getCategoryType()),
                        zeroIfNull(summary.getAmount())))
                .toList();
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
