package com.atlas.domains.driver.api.controller;

import com.atlas.domains.driver.api.request.FuelRecordRequest;
import com.atlas.domains.driver.api.response.FuelRecordResponse;
import com.atlas.domains.driver.application.usecase.DeleteFuelRecordUseCase;
import com.atlas.domains.driver.application.usecase.FindFuelRecordUseCase;
import com.atlas.domains.driver.application.usecase.ListFuelRecordsUseCase;
import com.atlas.domains.driver.application.usecase.RegisterFuelUseCase;
import com.atlas.domains.driver.application.usecase.UpdateFuelRecordUseCase;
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
@RequestMapping("/api/v1/driver/fuel")
@Tag(name = "Driver Fuel")
@SecurityRequirement(name = "bearerAuth")
public class FuelController {

    private final RegisterFuelUseCase registerFuelUseCase;
    private final UpdateFuelRecordUseCase updateFuelRecordUseCase;
    private final DeleteFuelRecordUseCase deleteFuelRecordUseCase;
    private final FindFuelRecordUseCase findFuelRecordUseCase;
    private final ListFuelRecordsUseCase listFuelRecordsUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public FuelController(
            RegisterFuelUseCase registerFuelUseCase,
            UpdateFuelRecordUseCase updateFuelRecordUseCase,
            DeleteFuelRecordUseCase deleteFuelRecordUseCase,
            FindFuelRecordUseCase findFuelRecordUseCase,
            ListFuelRecordsUseCase listFuelRecordsUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.registerFuelUseCase = registerFuelUseCase;
        this.updateFuelRecordUseCase = updateFuelRecordUseCase;
        this.deleteFuelRecordUseCase = deleteFuelRecordUseCase;
        this.findFuelRecordUseCase = findFuelRecordUseCase;
        this.listFuelRecordsUseCase = listFuelRecordsUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a fuel record")
    public FuelRecordResponse register(@Valid @RequestBody FuelRecordRequest request) {
        return registerFuelUseCase.execute(authenticatedUserProvider.currentUserUuid(), request);
    }

    @GetMapping
    @Operation(summary = "List fuel records")
    public List<FuelRecordResponse> list() {
        return listFuelRecordsUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a fuel record")
    public FuelRecordResponse find(@PathVariable UUID uuid) {
        return findFuelRecordUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a fuel record")
    public FuelRecordResponse update(
            @PathVariable UUID uuid,
            @Valid @RequestBody FuelRecordRequest request) {
        return updateFuelRecordUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a fuel record")
    public void delete(@PathVariable UUID uuid) {
        deleteFuelRecordUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }
}
