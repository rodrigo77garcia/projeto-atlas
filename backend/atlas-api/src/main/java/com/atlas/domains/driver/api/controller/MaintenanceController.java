package com.atlas.domains.driver.api.controller;

import com.atlas.domains.driver.api.request.MaintenanceRecordRequest;
import com.atlas.domains.driver.api.response.MaintenanceRecordResponse;
import com.atlas.domains.driver.application.usecase.DeleteMaintenanceRecordUseCase;
import com.atlas.domains.driver.application.usecase.FindMaintenanceRecordUseCase;
import com.atlas.domains.driver.application.usecase.ListMaintenanceRecordsUseCase;
import com.atlas.domains.driver.application.usecase.RegisterMaintenanceUseCase;
import com.atlas.domains.driver.application.usecase.UpdateMaintenanceRecordUseCase;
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
@RequestMapping("/api/v1/driver/maintenance")
@Tag(name = "Driver Maintenance")
@SecurityRequirement(name = "bearerAuth")
public class MaintenanceController {

    private final RegisterMaintenanceUseCase registerMaintenanceUseCase;
    private final UpdateMaintenanceRecordUseCase updateMaintenanceRecordUseCase;
    private final DeleteMaintenanceRecordUseCase deleteMaintenanceRecordUseCase;
    private final FindMaintenanceRecordUseCase findMaintenanceRecordUseCase;
    private final ListMaintenanceRecordsUseCase listMaintenanceRecordsUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public MaintenanceController(
            RegisterMaintenanceUseCase registerMaintenanceUseCase,
            UpdateMaintenanceRecordUseCase updateMaintenanceRecordUseCase,
            DeleteMaintenanceRecordUseCase deleteMaintenanceRecordUseCase,
            FindMaintenanceRecordUseCase findMaintenanceRecordUseCase,
            ListMaintenanceRecordsUseCase listMaintenanceRecordsUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.registerMaintenanceUseCase = registerMaintenanceUseCase;
        this.updateMaintenanceRecordUseCase = updateMaintenanceRecordUseCase;
        this.deleteMaintenanceRecordUseCase = deleteMaintenanceRecordUseCase;
        this.findMaintenanceRecordUseCase = findMaintenanceRecordUseCase;
        this.listMaintenanceRecordsUseCase = listMaintenanceRecordsUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a maintenance record")
    public MaintenanceRecordResponse register(@Valid @RequestBody MaintenanceRecordRequest request) {
        return registerMaintenanceUseCase.execute(authenticatedUserProvider.currentUserUuid(), request);
    }

    @GetMapping
    @Operation(summary = "List maintenance records")
    public List<MaintenanceRecordResponse> list() {
        return listMaintenanceRecordsUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a maintenance record")
    public MaintenanceRecordResponse find(@PathVariable UUID uuid) {
        return findMaintenanceRecordUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a maintenance record")
    public MaintenanceRecordResponse update(
            @PathVariable UUID uuid,
            @Valid @RequestBody MaintenanceRecordRequest request) {
        return updateMaintenanceRecordUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a maintenance record")
    public void delete(@PathVariable UUID uuid) {
        deleteMaintenanceRecordUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }
}
