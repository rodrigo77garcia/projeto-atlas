package com.atlas.domains.finance.application.validator;

import com.atlas.domains.finance.api.request.FinancialTransactionRequest;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.exception.FinancialCategoryNotFoundException;
import com.atlas.domains.finance.domain.exception.InactiveFinancialCategoryException;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class FinancialTransactionValidator {

    private final FinancialCategoryRepository financialCategoryRepository;

    public FinancialTransactionValidator(FinancialCategoryRepository financialCategoryRepository) {
        this.financialCategoryRepository = financialCategoryRepository;
    }

    public void validateCategoryCanReceiveTransaction(UUID userUuid, FinancialTransactionRequest request) {
        FinancialCategory category = financialCategoryRepository.findByUuidAndUserUuid(request.categoryUuid(), userUuid)
                .orElseThrow(() -> new FinancialCategoryNotFoundException("Financial category was not found."));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new InactiveFinancialCategoryException("Inactive financial categories cannot receive transactions.");
        }
    }
}
