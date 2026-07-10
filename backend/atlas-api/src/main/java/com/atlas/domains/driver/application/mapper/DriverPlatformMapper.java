package com.atlas.domains.driver.application.mapper;

import com.atlas.domains.driver.api.request.DriverPlatformRequest;
import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.domain.entity.DriverPlatform;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DriverPlatformMapper {

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    DriverPlatform toEntity(DriverPlatformRequest request);

    DriverPlatformResponse toResponse(DriverPlatform driverPlatform);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "userUuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(DriverPlatformRequest request, @MappingTarget DriverPlatform driverPlatform);
}
