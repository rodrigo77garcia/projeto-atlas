package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.FinancialSummaryResponse;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FinancialSummaryUseCaseTest {

    private final FinancialTransactionRepository financialTransactionRepository =
            mock(FinancialTransactionRepository.class);

    private final GetFinancialSummaryUseCase getFinancialSummaryUseCase =
            new GetFinancialSummaryUseCase(financialTransactionRepository);

    @Test
    void returnsZeroSummaryWhenThereAreNoTransactions() {
        UUID userUuid = UUID.randomUUID();

        when(financialTransactionRepository.summarizeByUserUuid(userUuid)).thenReturn(null);

        FinancialSummaryResponse response = getFinancialSummaryUseCase.execute(userUuid);

        assertThat(response.totalIncome()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.totalExpense()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.netBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calculatesNetBalanceFromIncomeAndExpense() {
        UUID userUuid = UUID.randomUUID();

        when(financialTransactionRepository.summarizeByUserUuid(userUuid))
                .thenReturn(new SummaryProjection(new BigDecimal("350.00"), new BigDecimal("125.50")));

        FinancialSummaryResponse response = getFinancialSummaryUseCase.execute(userUuid);

        assertThat(response.totalIncome()).isEqualByComparingTo("350.00");
        assertThat(response.totalExpense()).isEqualByComparingTo("125.50");
        assertThat(response.netBalance()).isEqualByComparingTo("224.50");
    }

    private record SummaryProjection(
            BigDecimal totalIncome,
            BigDecimal totalExpense) implements FinancialTransactionRepository.FinancialSummaryProjection {

        @Override
        public BigDecimal getTotalIncome() {
            return totalIncome;
        }

        @Override
        public BigDecimal getTotalExpense() {
            return totalExpense;
        }
    }
}
