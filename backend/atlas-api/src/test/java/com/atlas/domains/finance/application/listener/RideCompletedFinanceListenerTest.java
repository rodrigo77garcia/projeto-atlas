package com.atlas.domains.finance.application.listener;

import com.atlas.domains.driver.application.event.RideCompletedEvent;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RideCompletedFinanceListenerTest {

    @Mock
    private FinancialCategoryRepository financialCategoryRepository;

    @Mock
    private FinancialTransactionRepository financialTransactionRepository;

    @InjectMocks
    private RideCompletedFinanceListener rideCompletedFinanceListener;

    @Test
    void createsIncomeTransactionForCompletedRide() {
        UUID userUuid = UUID.randomUUID();
        UUID categoryUuid = UUID.randomUUID();
        RideCompletedEvent event = event(userUuid, UUID.randomUUID(), "100.00", "15.00");
        FinancialCategory category = category(userUuid, categoryUuid);

        when(financialTransactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid,
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                event.rideUuid())).thenReturn(false);
        when(financialCategoryRepository.findByUserUuidAndTechnicalCode(
                userUuid,
                RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE)).thenReturn(Optional.of(category));

        rideCompletedFinanceListener.on(event);

        ArgumentCaptor<FinancialTransaction> transactionCaptor = ArgumentCaptor.forClass(FinancialTransaction.class);
        verify(financialTransactionRepository).save(transactionCaptor.capture());
        FinancialTransaction transaction = transactionCaptor.getValue();

        assertThat(transaction.getUserUuid()).isEqualTo(userUuid);
        assertThat(transaction.getCategoryUuid()).isEqualTo(categoryUuid);
        assertThat(transaction.getAmount()).isEqualByComparingTo("115.00");
        assertThat(transaction.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(transaction.getSource()).isEqualTo(TransactionSource.DRIVER);
        assertThat(transaction.getSourceReferenceType()).isEqualTo(RideCompletedFinanceListener.RIDE_REFERENCE_TYPE);
        assertThat(transaction.getSourceReferenceUuid()).isEqualTo(event.rideUuid());
        assertThat(transaction.getSourceEventId()).isEqualTo(event.eventId());
        assertThat(transaction.getActive()).isTrue();
    }

    @Test
    void provisionsTechnicalCategoryWhenMissing() {
        UUID userUuid = UUID.randomUUID();
        RideCompletedEvent event = event(userUuid, UUID.randomUUID(), "50.00", "5.00");

        when(financialTransactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid,
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                event.rideUuid())).thenReturn(false);
        when(financialCategoryRepository.findByUserUuidAndTechnicalCode(
                userUuid,
                RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE)).thenReturn(Optional.empty());
        when(financialCategoryRepository.save(any(FinancialCategory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        rideCompletedFinanceListener.on(event);

        ArgumentCaptor<FinancialCategory> categoryCaptor = ArgumentCaptor.forClass(FinancialCategory.class);
        verify(financialCategoryRepository).save(categoryCaptor.capture());
        FinancialCategory category = categoryCaptor.getValue();
        assertThat(category.getUserUuid()).isEqualTo(userUuid);
        assertThat(category.getName()).isEqualTo("Driver Ride Income");
        assertThat(category.getType()).isEqualTo(CategoryType.INCOME);
        assertThat(category.getTechnicalCode()).isEqualTo(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);
        assertThat(category.getActive()).isTrue();
    }

    @Test
    void reusesExistingTechnicalCategory() {
        UUID userUuid = UUID.randomUUID();
        FinancialCategory category = category(userUuid, UUID.randomUUID());
        RideCompletedEvent event = event(userUuid, UUID.randomUUID(), "50.00", "5.00");

        when(financialTransactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid,
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                event.rideUuid())).thenReturn(false);
        when(financialCategoryRepository.findByUserUuidAndTechnicalCode(
                userUuid,
                RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE)).thenReturn(Optional.of(category));

        rideCompletedFinanceListener.on(event);

        verify(financialCategoryRepository, never()).save(any(FinancialCategory.class));
        verify(financialTransactionRepository).save(any(FinancialTransaction.class));
    }

    @Test
    void ignoresDuplicateSourceReference() {
        UUID userUuid = UUID.randomUUID();
        RideCompletedEvent event = event(userUuid, UUID.randomUUID(), "50.00", "5.00");

        when(financialTransactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid,
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                event.rideUuid())).thenReturn(true);

        rideCompletedFinanceListener.on(event);

        verify(financialCategoryRepository, never()).findByUserUuidAndTechnicalCode(any(), any());
        verify(financialTransactionRepository, never()).save(any(FinancialTransaction.class));
    }

    @Test
    void doesNotSilentlyIgnoreFinanceFailures() {
        UUID userUuid = UUID.randomUUID();
        RideCompletedEvent event = event(userUuid, UUID.randomUUID(), "50.00", "5.00");
        FinancialCategory category = category(userUuid, UUID.randomUUID());

        when(financialTransactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid,
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                event.rideUuid())).thenReturn(false);
        when(financialCategoryRepository.findByUserUuidAndTechnicalCode(
                userUuid,
                RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE)).thenReturn(Optional.of(category));
        when(financialTransactionRepository.save(any(FinancialTransaction.class)))
                .thenThrow(new IllegalStateException("Finance persistence failed"));

        assertThatThrownBy(() -> rideCompletedFinanceListener.on(event))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Finance persistence failed");
    }

    private RideCompletedEvent event(UUID userUuid, UUID rideUuid, String grossAmount, String tipsAmount) {
        return new RideCompletedEvent(
                UUID.randomUUID(),
                userUuid,
                rideUuid,
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal(grossAmount),
                new BigDecimal(tipsAmount),
                Instant.parse("2026-07-10T12:30:00Z"));
    }

    private FinancialCategory category(UUID userUuid, UUID categoryUuid) {
        Instant now = Instant.now();
        FinancialCategory category = new FinancialCategory();
        category.setUuid(categoryUuid);
        category.setUserUuid(userUuid);
        category.setName("Driver Ride Income");
        category.setType(CategoryType.INCOME);
        category.setDescription("Technical category for income generated by completed rides.");
        category.setIcon("car");
        category.setColor("#2563EB");
        category.setTechnicalCode(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);
        category.setActive(true);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        return category;
    }
}
