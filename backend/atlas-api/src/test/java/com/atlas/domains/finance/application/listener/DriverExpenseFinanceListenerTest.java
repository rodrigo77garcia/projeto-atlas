package com.atlas.domains.finance.application.listener;

import com.atlas.domains.driver.application.event.FuelRegisteredEvent;
import com.atlas.domains.driver.application.event.MaintenanceRegisteredEvent;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.model.TransactionType;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverExpenseFinanceListenerTest {

    @Mock private FinancialCategoryRepository categoryRepository;
    @Mock private FinancialTransactionRepository transactionRepository;
    private DriverExpenseFinanceListener listener;

    @BeforeEach
    void setUp() {
        listener = new DriverExpenseFinanceListener(categoryRepository, transactionRepository);
    }

    @Test
    void createsFuelExpenseWithTechnicalCategory() {
        UUID userUuid = UUID.randomUUID();
        UUID recordUuid = UUID.randomUUID();
        when(transactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid, DriverExpenseFinanceListener.FUEL_REFERENCE_TYPE, recordUuid)).thenReturn(false);
        when(categoryRepository.findByUserUuidAndTechnicalCode(
                userUuid, DriverExpenseFinanceListener.DRIVER_FUEL_EXPENSE_CODE)).thenReturn(Optional.empty());
        when(categoryRepository.save(any(FinancialCategory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        listener.on(new FuelRegisteredEvent(UUID.randomUUID(), userUuid, recordUuid,
                UUID.randomUUID(), new BigDecimal("220.00"), Instant.now()));

        ArgumentCaptor<FinancialTransaction> captor = ArgumentCaptor.forClass(FinancialTransaction.class);
        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getAmount()).isEqualByComparingTo("220.00");
        assertThat(captor.getValue().getType()).isEqualTo(TransactionType.EXPENSE);
        assertThat(captor.getValue().getSourceReferenceUuid()).isEqualTo(recordUuid);
        verify(categoryRepository).save(org.mockito.ArgumentMatchers.argThat(category ->
                category.getType() == CategoryType.EXPENSE
                        && DriverExpenseFinanceListener.DRIVER_FUEL_EXPENSE_CODE
                                .equals(category.getTechnicalCode())));
    }

    @Test
    void createsMaintenanceExpense() {
        UUID userUuid = UUID.randomUUID();
        UUID recordUuid = UUID.randomUUID();
        FinancialCategory category = new FinancialCategory();
        category.setUuid(UUID.randomUUID());
        category.setType(CategoryType.EXPENSE);
        category.setTechnicalCode(DriverExpenseFinanceListener.DRIVER_MAINTENANCE_EXPENSE_CODE);
        category.setActive(true);
        when(categoryRepository.findByUserUuidAndTechnicalCode(
                userUuid, DriverExpenseFinanceListener.DRIVER_MAINTENANCE_EXPENSE_CODE))
                .thenReturn(Optional.of(category));

        listener.on(new MaintenanceRegisteredEvent(UUID.randomUUID(), userUuid, recordUuid,
                UUID.randomUUID(), new BigDecimal("450.00"), Instant.now()));

        ArgumentCaptor<FinancialTransaction> captor = ArgumentCaptor.forClass(FinancialTransaction.class);
        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getCategoryUuid()).isEqualTo(category.getUuid());
        assertThat(captor.getValue().getSourceReferenceType())
                .isEqualTo(DriverExpenseFinanceListener.MAINTENANCE_REFERENCE_TYPE);
    }

    @Test
    void ignoresAlreadyProcessedReference() {
        UUID userUuid = UUID.randomUUID();
        UUID recordUuid = UUID.randomUUID();
        when(transactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid, DriverExpenseFinanceListener.FUEL_REFERENCE_TYPE, recordUuid)).thenReturn(true);

        listener.on(new FuelRegisteredEvent(UUID.randomUUID(), userUuid, recordUuid,
                UUID.randomUUID(), BigDecimal.TEN, Instant.now()));

        verify(categoryRepository, never()).findByUserUuidAndTechnicalCode(any(), any());
        verify(transactionRepository, never()).save(any());
    }
}
