package com.atlas.domains.finance.application.mapper;

import com.atlas.domains.finance.api.request.FinancialCategoryRequest;
import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FinancialCategoryMapper {

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "technicalCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    FinancialCategory toEntity(FinancialCategoryRequest request);

    FinancialCategoryResponse toResponse(FinancialCategory category);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "technicalCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(FinancialCategoryRequest request, @MappingTarget FinancialCategory category);
}
