package com.atlas.domains.driver.application.usecase;

import com.atlas.domains.driver.api.request.VehicleRequest;
import com.atlas.domains.driver.api.response.VehicleResponse;
import com.atlas.domains.driver.application.mapper.VehicleMapper;
import com.atlas.domains.driver.application.validator.VehicleValidator;
import com.atlas.domains.driver.domain.entity.Vehicle;
import com.atlas.domains.driver.domain.model.FuelType;
import com.atlas.domains.driver.domain.repository.VehicleRepository;
import java.math.BigDecimal;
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
class CreateVehicleUseCaseTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private VehicleValidator vehicleValidator;

    @InjectMocks
    private CreateVehicleUseCase createVehicleUseCase;

    @Test
    void createsVehicleForAuthenticatedUser() {
        UUID userUuid = UUID.randomUUID();
        VehicleRequest request = new VehicleRequest(
                "Work Car",
                "ABC1D23",
                "Toyota",
                "Corolla",
                2020,
                2021,
                FuelType.FLEX,
                new BigDecimal("10.50"));

        Vehicle vehicle = new Vehicle();
        vehicle.setNickname(request.nickname());
        vehicle.setPlate(request.plate());
        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setManufactureYear(request.manufactureYear());
        vehicle.setModelYear(request.modelYear());
        vehicle.setFuelType(request.fuelType());
        vehicle.setAverageConsumptionKmPerLiter(request.averageConsumptionKmPerLiter());

        Vehicle savedVehicle = new Vehicle();
        savedVehicle.setUuid(UUID.randomUUID());
        savedVehicle.setUserUuid(userUuid);
        savedVehicle.setNickname(request.nickname());
        savedVehicle.setPlate(request.plate());
        savedVehicle.setBrand(request.brand());
        savedVehicle.setModel(request.model());
        savedVehicle.setManufactureYear(request.manufactureYear());
        savedVehicle.setModelYear(request.modelYear());
        savedVehicle.setFuelType(request.fuelType());
        savedVehicle.setAverageConsumptionKmPerLiter(request.averageConsumptionKmPerLiter());
        savedVehicle.setActive(true);
        savedVehicle.setCreatedAt(Instant.now());
        savedVehicle.setUpdatedAt(Instant.now());

        VehicleResponse response = new VehicleResponse(
                savedVehicle.getUuid(),
                savedVehicle.getNickname(),
                savedVehicle.getPlate(),
                savedVehicle.getBrand(),
                savedVehicle.getModel(),
                savedVehicle.getManufactureYear(),
                savedVehicle.getModelYear(),
                savedVehicle.getFuelType(),
                savedVehicle.getAverageConsumptionKmPerLiter(),
                savedVehicle.getActive(),
                savedVehicle.getCreatedAt(),
                savedVehicle.getUpdatedAt());

        when(vehicleMapper.toEntity(request)).thenReturn(vehicle);
        when(vehicleRepository.save(vehicle)).thenReturn(savedVehicle);
        when(vehicleMapper.toResponse(savedVehicle)).thenReturn(response);

        VehicleResponse result = createVehicleUseCase.execute(userUuid, request);

        ArgumentCaptor<Vehicle> vehicleCaptor = ArgumentCaptor.forClass(Vehicle.class);
        verify(vehicleValidator).validateCreate(userUuid, request);
        verify(vehicleRepository).save(vehicleCaptor.capture());

        Vehicle persistedVehicle = vehicleCaptor.getValue();
        assertThat(persistedVehicle.getUuid()).isNotNull();
        assertThat(persistedVehicle.getUserUuid()).isEqualTo(userUuid);
        assertThat(persistedVehicle.getActive()).isTrue();
        assertThat(persistedVehicle.getCreatedAt()).isNotNull();
        assertThat(persistedVehicle.getUpdatedAt()).isNotNull();
        assertThat(result).isEqualTo(response);
    }
}
