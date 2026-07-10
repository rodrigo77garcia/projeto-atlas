package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.response.VehicleResponse;
import com.atlas.domains.driver.application.mapper.VehicleMapper;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListVehiclesUseCase {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;

    public ListVehiclesUseCase(
            VehicleRepository vehicleRepository,
            VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> execute(UUID userUuid) {
        return vehicleRepository.findByUserUuidAndActiveTrueOrderByNicknameAsc(userUuid)
                .stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }
}
