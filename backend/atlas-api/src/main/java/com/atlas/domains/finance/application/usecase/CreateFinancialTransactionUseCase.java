package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.request.FinancialTransactionRequest;
import com.atlas.domains.finance.api.response.FinancialTransactionResponse;
import com.atlas.domains.finance.application.mapper.FinancialTransactionMapper;
import com.atlas.domains.finance.application.validator.FinancialTransactionValidator;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateFinancialTransactionUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;
    private final FinancialTransactionMapper financialTransactionMapper;
    private final FinancialTransactionValidator financialTransactionValidator;

    public CreateFinancialTransactionUseCase(
            FinancialTransactionRepository financialTransactionRepository,
            FinancialTransactionMapper financialTransactionMapper,
            FinancialTransactionValidator financialTransactionValidator) {
        this.financialTransactionRepository = financialTransactionRepository;
        this.financialTransactionMapper = financialTransactionMapper;
        this.financialTransactionValidator = financialTransactionValidator;
    }

    @Transactional
    public FinancialTransactionResponse execute(UUID userUuid, FinancialTransactionRequest request) {
        financialTransactionValidator.validateCategoryCanReceiveTransaction(userUuid, request);

        Instant now = Instant.now();
        FinancialTransaction transaction = financialTransactionMapper.toEntity(request);
        transaction.setUuid(UUID.randomUUID());
        transaction.setUserUuid(userUuid);
        transaction.setActive(true);
        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);

        FinancialTransaction savedTransaction = financialTransactionRepository.save(transaction);
        return financialTransactionMapper.toResponse(savedTransaction);
    }
}
