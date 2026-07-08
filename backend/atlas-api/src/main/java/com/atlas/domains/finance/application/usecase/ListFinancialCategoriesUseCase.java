package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.application.mapper.FinancialCategoryMapper;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListFinancialCategoriesUseCase {

    private final FinancialCategoryRepository financialCategoryRepository;
    private final FinancialCategoryMapper financialCategoryMapper;

    public ListFinancialCategoriesUseCase(
            FinancialCategoryRepository financialCategoryRepository,
            FinancialCategoryMapper financialCategoryMapper) {
        this.financialCategoryRepository = financialCategoryRepository;
        this.financialCategoryMapper = financialCategoryMapper;
    }

    @Transactional(readOnly = true)
    public List<FinancialCategoryResponse> execute(UUID userUuid) {
        return financialCategoryRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid)
                .stream()
                .map(financialCategoryMapper::toResponse)
                .toList();
    }
}
