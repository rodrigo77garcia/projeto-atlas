package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.request.FinancialCategoryRequest;
import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.application.mapper.FinancialCategoryMapper;
import com.atlas.domains.finance.application.validator.FinancialCategoryValidator;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateFinancialCategoryUseCase {

    private final FinancialCategoryRepository financialCategoryRepository;
    private final FinancialCategoryMapper financialCategoryMapper;
    private final FinancialCategoryValidator financialCategoryValidator;

    public CreateFinancialCategoryUseCase(
            FinancialCategoryRepository financialCategoryRepository,
            FinancialCategoryMapper financialCategoryMapper,
            FinancialCategoryValidator financialCategoryValidator) {
        this.financialCategoryRepository = financialCategoryRepository;
        this.financialCategoryMapper = financialCategoryMapper;
        this.financialCategoryValidator = financialCategoryValidator;
    }

    @Transactional
    public FinancialCategoryResponse execute(UUID userUuid, FinancialCategoryRequest request) {
        financialCategoryValidator.validateCreate(userUuid, request);

        Instant now = Instant.now();
        FinancialCategory category = financialCategoryMapper.toEntity(request);
        category.setUuid(UUID.randomUUID());
        category.setUserUuid(userUuid);
        category.setActive(true);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);

        FinancialCategory savedCategory = financialCategoryRepository.save(category);
        return financialCategoryMapper.toResponse(savedCategory);
    }
}
