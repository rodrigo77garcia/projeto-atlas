package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.FinancialSummaryResponse;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetFinancialSummaryUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;

    public GetFinancialSummaryUseCase(FinancialTransactionRepository financialTransactionRepository) {
        this.financialTransactionRepository = financialTransactionRepository;
    }

    @Transactional(readOnly = true)
    public FinancialSummaryResponse execute(UUID userUuid) {
        FinancialTransactionRepository.FinancialSummaryProjection summary =
                financialTransactionRepository.summarizeByUserUuid(userUuid);

        BigDecimal totalIncome = summary == null ? BigDecimal.ZERO : zeroIfNull(summary.getTotalIncome());
        BigDecimal totalExpense = summary == null ? BigDecimal.ZERO : zeroIfNull(summary.getTotalExpense());

        return new FinancialSummaryResponse(
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense));
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
