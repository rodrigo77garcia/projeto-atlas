package com.atlas.domains.finance.application.mapper;

import com.atlas.domains.finance.api.request.FinancialTransactionRequest;
import com.atlas.domains.finance.api.response.FinancialTransactionResponse;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FinancialTransactionMapper {

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "sourceReferenceType", ignore = true)
    @Mapping(target = "sourceReferenceUuid", ignore = true)
    @Mapping(target = "sourceEventId", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    FinancialTransaction toEntity(FinancialTransactionRequest request);

    FinancialTransactionResponse toResponse(FinancialTransaction transaction);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "sourceReferenceType", ignore = true)
    @Mapping(target = "sourceReferenceUuid", ignore = true)
    @Mapping(target = "sourceEventId", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(FinancialTransactionRequest request, @MappingTarget FinancialTransaction transaction);
}
