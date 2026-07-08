package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.exception.FinancialTransactionNotFoundException;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteFinancialTransactionUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;

    public DeleteFinancialTransactionUseCase(FinancialTransactionRepository financialTransactionRepository) {
        this.financialTransactionRepository = financialTransactionRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID transactionUuid) {
        FinancialTransaction transaction = financialTransactionRepository.findByUuidAndUserUuid(transactionUuid, userUuid)
                .orElseThrow(() -> new FinancialTransactionNotFoundException("Financial transaction was not found."));

        transaction.setActive(false);
        transaction.setUpdatedAt(Instant.now());
        financialTransactionRepository.save(transaction);
    }
}
