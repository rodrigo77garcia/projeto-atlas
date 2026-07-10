package com.atlas.domains.driver.api.controller;

import com.atlas.domains.driver.api.request.VehicleRequest;
import com.atlas.domains.driver.api.response.VehicleResponse;
import com.atlas.domains.driver.application.usecase.CreateVehicleUseCase;
import com.atlas.domains.driver.application.usecase.DeleteVehicleUseCase;
import com.atlas.domains.driver.application.usecase.FindVehicleUseCase;
import com.atlas.domains.driver.application.usecase.ListVehiclesUseCase;
import com.atlas.domains.driver.application.usecase.UpdateVehicleUseCase;
import com.atlas.platform.security.AuthenticatedUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/driver/vehicles")
@Tag(name = "Driver Vehicles")
@SecurityRequirement(name = "bearerAuth")
public class VehicleController {

    private final CreateVehicleUseCase createVehicleUseCase;
    private final UpdateVehicleUseCase updateVehicleUseCase;
    private final DeleteVehicleUseCase deleteVehicleUseCase;
    private final FindVehicleUseCase findVehicleUseCase;
    private final ListVehiclesUseCase listVehiclesUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public VehicleController(
            CreateVehicleUseCase createVehicleUseCase,
            UpdateVehicleUseCase updateVehicleUseCase,
            DeleteVehicleUseCase deleteVehicleUseCase,
            FindVehicleUseCase findVehicleUseCase,
            ListVehiclesUseCase listVehiclesUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.createVehicleUseCase = createVehicleUseCase;
        this.updateVehicleUseCase = updateVehicleUseCase;
        this.deleteVehicleUseCase = deleteVehicleUseCase;
        this.findVehicleUseCase = findVehicleUseCase;
        this.listVehiclesUseCase = listVehiclesUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a vehicle")
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return createVehicleUseCase.execute(authenticatedUserProvider.currentUserUuid(), request);
    }

    @GetMapping
    @Operation(summary = "List vehicles")
    public List<VehicleResponse> list() {
        return listVehiclesUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a vehicle")
    public VehicleResponse find(@PathVariable UUID uuid) {
        return findVehicleUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a vehicle")
    public VehicleResponse update(
            @PathVariable UUID uuid,
            @Valid @RequestBody VehicleRequest request) {
        return updateVehicleUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a vehicle")
    public void delete(@PathVariable UUID uuid) {
        deleteVehicleUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }
}
