package com.atlas.domains.driver.application.mapper;

import com.atlas.domains.driver.api.request.FuelRecordRequest;
import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.domain.entity.FuelRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FuelRecordMapper {

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    FuelRecord toEntity(FuelRecordRequest request);

    FuelRecordResponse toResponse(FuelRecord fuelRecord);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(FuelRecordRequest request, @MappingTarget FuelRecord fuelRecord);
}
