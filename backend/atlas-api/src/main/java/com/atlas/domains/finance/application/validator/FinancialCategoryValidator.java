package com.atlas.domains.finance.application.validator;

import com.atlas.domains.finance.api.request.FinancialCategoryRequest;
import com.atlas.domains.finance.domain.exception.FinancialCategoryAlreadyExistsException;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class FinancialCategoryValidator {

    private final FinancialCategoryRepository financialCategoryRepository;

    public FinancialCategoryValidator(FinancialCategoryRepository financialCategoryRepository) {
        this.financialCategoryRepository = financialCategoryRepository;
    }

    public void validateCreate(UUID userUuid, FinancialCategoryRequest request) {
        if (financialCategoryRepository.existsByUserUuidAndNameIgnoreCaseAndTechnicalCodeIsNull(
                userUuid,
                request.name())) {
            throw new FinancialCategoryAlreadyExistsException("A financial category with this name already exists.");
        }
    }

    public void validateUpdate(UUID userUuid, UUID categoryUuid, FinancialCategoryRequest request) {
        if (financialCategoryRepository.existsByUserUuidAndNameIgnoreCaseAndTechnicalCodeIsNullAndUuidNot(
                userUuid,
                request.name(),
                categoryUuid)) {
            throw new FinancialCategoryAlreadyExistsException("A financial category with this name already exists.");
        }
    }
}
