package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.MonthlySummaryResponse;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetMonthlySummaryUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;

    public GetMonthlySummaryUseCase(FinancialTransactionRepository financialTransactionRepository) {
        this.financialTransactionRepository = financialTransactionRepository;
    }

    @Transactional(readOnly = true)
    public List<MonthlySummaryResponse> execute(UUID userUuid) {
        return financialTransactionRepository.summarizeMonthlyByUserUuid(userUuid)
                .stream()
                .map(summary -> {
                    BigDecimal income = zeroIfNull(summary.getIncome());
                    BigDecimal expense = zeroIfNull(summary.getExpense());
                    return new MonthlySummaryResponse(
                            "%04d-%02d".formatted(summary.getYear(), summary.getMonthNumber()),
                            income,
                            expense,
                            income.subtract(expense));
                })
                .toList();
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
