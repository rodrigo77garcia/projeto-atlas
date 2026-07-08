package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.request.FinancialTransactionRequest;
import com.atlas.domains.finance.api.response.FinancialTransactionResponse;
import com.atlas.domains.finance.application.mapper.FinancialTransactionMapper;
import com.atlas.domains.finance.application.validator.FinancialTransactionValidator;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateFinancialTransactionUseCaseTest {

    @Mock
    private FinancialTransactionRepository financialTransactionRepository;

    @Mock
    private FinancialTransactionMapper financialTransactionMapper;

    @Mock
    private FinancialTransactionValidator financialTransactionValidator;

    @InjectMocks
    private CreateFinancialTransactionUseCase createFinancialTransactionUseCase;

    @Test
    void createsFinancialTransactionForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        UUID categoryUuid = UUID.randomUUID();
        Instant occurredAt = Instant.now();
        FinancialTransactionRequest request = new FinancialTransactionRequest(
                categoryUuid,
                new BigDecimal("120.50"),
                TransactionType.INCOME,
                TransactionSource.MANUAL,
                occurredAt,
                "Ride-hailing income");

        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setCategoryUuid(categoryUuid);
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setSource(request.source());
        transaction.setOccurredAt(request.occurredAt());
        transaction.setDescription(request.description());

        FinancialTransaction savedTransaction = new FinancialTransaction();
        savedTransaction.setUuid(UUID.randomUUID());
        savedTransaction.setUserUuid(userUuid);
        savedTransaction.setCategoryUuid(categoryUuid);
        savedTransaction.setAmount(request.amount());
        savedTransaction.setType(request.type());
        savedTransaction.setSource(request.source());
        savedTransaction.setOccurredAt(request.occurredAt());
        savedTransaction.setDescription(request.description());
        savedTransaction.setActive(true);
        savedTransaction.setCreatedAt(Instant.now());
        savedTransaction.setUpdatedAt(Instant.now());

        FinancialTransactionResponse response = new FinancialTransactionResponse(
                savedTransaction.getUuid(),
                savedTransaction.getCategoryUuid(),
                savedTransaction.getAmount(),
                savedTransaction.getType(),
                savedTransaction.getSource(),
                savedTransaction.getOccurredAt(),
                savedTransaction.getDescription(),
                savedTransaction.getActive(),
                savedTransaction.getCreatedAt(),
                savedTransaction.getUpdatedAt());

        when(financialTransactionMapper.toEntity(request)).thenReturn(transaction);
        when(financialTransactionRepository.save(transaction)).thenReturn(savedTransaction);
        when(financialTransactionMapper.toResponse(savedTransaction)).thenReturn(response);

        FinancialTransactionResponse result = createFinancialTransactionUseCase.execute(userUuid, request);

        ArgumentCaptor<FinancialTransaction> transactionCaptor = ArgumentCaptor.forClass(FinancialTransaction.class);
        verify(financialTransactionValidator).validateCategoryCanReceiveTransaction(userUuid, request);
        verify(financialTransactionRepository).save(transactionCaptor.capture());

        FinancialTransaction persistedTransaction = transactionCaptor.getValue();
        assertThat(persistedTransaction.getUuid()).isNotNull();
        assertThat(persistedTransaction.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedTransaction.getActive()).isTrue();
        assertThat(persistedTransaction.getCreatedAt()).isNotNull();
        assertThat(persistedTransaction.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
