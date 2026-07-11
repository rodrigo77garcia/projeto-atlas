package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.request.FinancialCategoryRequest;
import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.application.mapper.FinancialCategoryMapper;
import com.atlas.domains.finance.application.validator.FinancialCategoryValidator;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.exception.FinancialCategoryNotFoundException;
import com.atlas.domains.finance.domain.exception.TechnicalFinancialCategoryModificationException;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateFinancialCategoryUseCase {

    private final FinancialCategoryRepository financialCategoryRepository;
    private final FinancialCategoryMapper financialCategoryMapper;
    private final FinancialCategoryValidator financialCategoryValidator;

    public UpdateFinancialCategoryUseCase(
            FinancialCategoryRepository financialCategoryRepository,
            FinancialCategoryMapper financialCategoryMapper,
            FinancialCategoryValidator financialCategoryValidator) {
        this.financialCategoryRepository = financialCategoryRepository;
        this.financialCategoryMapper = financialCategoryMapper;
        this.financialCategoryValidator = financialCategoryValidator;
    }

    @Transactional
    public FinancialCategoryResponse execute(UUID userUuid, UUID categoryUuid, FinancialCategoryRequest request) {
        FinancialCategory category = financialCategoryRepository.findByUuidAndUserUuid(categoryUuid, userUuid)
                .orElseThrow(() -> new FinancialCategoryNotFoundException("Financial category was not found."));

        if (category.getTechnicalCode() != null) {
            throw new TechnicalFinancialCategoryModificationException(
                    "Technical financial categories are managed by the system and cannot be updated.");
        }

        financialCategoryValidator.validateUpdate(userUuid, categoryUuid, request);

        financialCategoryMapper.updateEntity(request, category);
        category.setUpdatedAt(Instant.now());

        FinancialCategory savedCategory = financialCategoryRepository.save(category);
        return financialCategoryMapper.toResponse(savedCategory);
    }
}
