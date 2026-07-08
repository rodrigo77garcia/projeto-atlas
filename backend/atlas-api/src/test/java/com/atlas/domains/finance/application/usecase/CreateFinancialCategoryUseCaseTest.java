package com.atlas.domains.finance.application.usecase;

import com.atlas.domains.finance.api.request.FinancialCategoryRequest;
import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.application.mapper.FinancialCategoryMapper;
import com.atlas.domains.finance.application.validator.FinancialCategoryValidator;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateFinancialCategoryUseCaseTest {

    @Mock
    private FinancialCategoryRepository financialCategoryRepository;

    @Mock
    private FinancialCategoryMapper financialCategoryMapper;

    @Mock
    private FinancialCategoryValidator financialCategoryValidator;

    @InjectMocks
    private CreateFinancialCategoryUseCase createFinancialCategoryUseCase;

    @Test
    void createsFinancialCategoryForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        FinancialCategoryRequest request = new FinancialCategoryRequest(
                "Fuel",
                CategoryType.EXPENSE,
                "Ride-hailing fuel expenses",
                "fuel",
                "#FFAA00");

        FinancialCategory category = new FinancialCategory();
        category.setName(request.name());
        category.setType(request.type());
        category.setDescription(request.description());
        category.setIcon(request.icon());
        category.setColor(request.color());

        FinancialCategory savedCategory = new FinancialCategory();
        savedCategory.setUuid(UUID.randomUUID());
        savedCategory.setName(request.name());
        savedCategory.setType(request.type());
        savedCategory.setDescription(request.description());
        savedCategory.setIcon(request.icon());
        savedCategory.setColor(request.color());
        savedCategory.setActive(true);
        savedCategory.setUserUuid(userUuid);
        savedCategory.setCreatedAt(Instant.now());
        savedCategory.setUpdatedAt(Instant.now());

        FinancialCategoryResponse response = new FinancialCategoryResponse(
                savedCategory.getUuid(),
                savedCategory.getName(),
                savedCategory.getType(),
                savedCategory.getDescription(),
                savedCategory.getIcon(),
                savedCategory.getColor(),
                savedCategory.getActive(),
                savedCategory.getCreatedAt(),
                savedCategory.getUpdatedAt());

        when(financialCategoryMapper.toEntity(request)).thenReturn(category);
        when(financialCategoryRepository.save(category)).thenReturn(savedCategory);
        when(financialCategoryMapper.toResponse(savedCategory)).thenReturn(response);

        FinancialCategoryResponse result = createFinancialCategoryUseCase.execute(userUuid, request);

        ArgumentCaptor<FinancialCategory> categoryCaptor = ArgumentCaptor.forClass(FinancialCategory.class);
        verify(financialCategoryValidator).validateCreate(userUuid, request);
        verify(financialCategoryRepository).save(categoryCaptor.capture());

        FinancialCategory persistedCategory = categoryCaptor.getValue();
        assertThat(persistedCategory.getUuid()).isNotNull();
        assertThat(persistedCategory.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedCategory.getActive()).isTrue();
        assertThat(persistedCategory.getCreatedAt()).isNotNull();
        assertThat(persistedCategory.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
