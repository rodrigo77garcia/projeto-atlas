package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.FinancialTransactionResponse;
import com.atlas.domains.finance.application.mapper.FinancialTransactionMapper;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListFinancialTransactionsUseCase {

    private final FinancialTransactionRepository financialTransactionRepository;
    private final FinancialTransactionMapper financialTransactionMapper;

    public ListFinancialTransactionsUseCase(
            FinancialTransactionRepository financialTransactionRepository,
            FinancialTransactionMapper financialTransactionMapper) {
        this.financialTransactionRepository = financialTransactionRepository;
        this.financialTransactionMapper = financialTransactionMapper;
    }

    @Transactional(readOnly = true)
    public List<FinancialTransactionResponse> execute(UUID userUuid) {
        return financialTransactionRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid)
                .stream()
                .map(financialTransactionMapper::toResponse)
                .toList();
    }
}
