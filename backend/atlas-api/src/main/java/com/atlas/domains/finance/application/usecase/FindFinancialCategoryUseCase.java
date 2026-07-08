package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.application.mapper.FinancialCategoryMapper;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.exception.FinancialCategoryNotFoundException;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindFinancialCategoryUseCase {

    private final FinancialCategoryRepository financialCategoryRepository;
    private final FinancialCategoryMapper financialCategoryMapper;

    public FindFinancialCategoryUseCase(
            FinancialCategoryRepository financialCategoryRepository,
            FinancialCategoryMapper financialCategoryMapper) {
        this.financialCategoryRepository = financialCategoryRepository;
        this.financialCategoryMapper = financialCategoryMapper;
    }

    @Transactional(readOnly = true)
    public FinancialCategoryResponse execute(UUID userUuid, UUID categoryUuid) {
        FinancialCategory category = financialCategoryRepository.findByUuidAndUserUuid(categoryUuid, userUuid)
                .orElseThrow(() -> new FinancialCategoryNotFoundException("Financial category was not found."));

        return financialCategoryMapper.toResponse(category);
    }
}
