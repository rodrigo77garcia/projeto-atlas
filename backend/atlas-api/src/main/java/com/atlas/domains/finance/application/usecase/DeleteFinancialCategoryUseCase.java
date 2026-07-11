package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.exception.FinancialCategoryNotFoundException;
import com.atlas.domains.finance.domain.exception.TechnicalFinancialCategoryModificationException;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteFinancialCategoryUseCase {

    private final FinancialCategoryRepository financialCategoryRepository;

    public DeleteFinancialCategoryUseCase(FinancialCategoryRepository financialCategoryRepository) {
        this.financialCategoryRepository = financialCategoryRepository;
    }

    @Transactional
    public void execute(UUID userUuid, UUID categoryUuid) {
        FinancialCategory category = financialCategoryRepository.findByUuidAndUserUuid(categoryUuid, userUuid)
                .orElseThrow(() -> new FinancialCategoryNotFoundException("Financial category was not found."));

        if (category.getTechnicalCode() != null) {
            throw new TechnicalFinancialCategoryModificationException(
                    "Technical financial categories are managed by the system and cannot be deleted.");
        }

        category.setActive(false);
        category.setUpdatedAt(Instant.now());
        financialCategoryRepository.save(category);
    }
}
