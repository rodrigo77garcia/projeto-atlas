package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.FinancialTransactionResponse;
import com.atlas.domains.finance.application.mapper.FinancialTransactionMapper;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.exception.FinancialTransactionNotFoundException;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindFinancialTransactionUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;
    private final FinancialTransactionMapper financialTransactionMapper;

    public FindFinancialTransactionUseCase(
            FinancialTransactionRepository financialTransactionRepository,
            FinancialTransactionMapper financialTransactionMapper) {
        this.financialTransactionRepository = financialTransactionRepository;
        this.financialTransactionMapper = financialTransactionMapper;
    }

    @Transactional(readOnly = true)
    public FinancialTransactionResponse execute(UUID userUuid, UUID transactionUuid) {
        FinancialTransaction transaction = financialTransactionRepository.findByUuidAndUserUuid(transactionUuid, userUuid)
                .orElseThrow(() -> new FinancialTransactionNotFoundException("Financial transaction was not found."));

        return financialTransactionMapper.toResponse(transaction);
    }
}
