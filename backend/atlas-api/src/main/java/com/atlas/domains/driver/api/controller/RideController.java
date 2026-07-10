package com.atlas.domains.driver.api.controller;

import com.atlas.domains.driver.api.request.CompleteRideRequest;
import com.atlas.domains.driver.api.request.RideRequest;
import com.atlas.domains.driver.api.response.RideResponse;
import com.atlas.domains.driver.application.usecase.CancelRideUseCase;
import com.atlas.domains.driver.application.usecase.CompleteRideUseCase;
import com.atlas.domains.driver.application.usecase.CreateRideUseCase;
import com.atlas.domains.driver.application.usecase.DeleteRideUseCase;
import com.atlas.domains.driver.application.usecase.FindRideUseCase;
import com.atlas.domains.driver.application.usecase.ListRidesUseCase;
import com.atlas.domains.driver.application.usecase.UpdateRideUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/v1/driver/rides")
@Tag(name = "Driver Rides")
@SecurityRequirement(name = "bearerAuth")
public class RideController {

    private final CreateRideUseCase createRideUseCase;
    private final UpdateRideUseCase updateRideUseCase;
    private final DeleteRideUseCase deleteRideUseCase;
    private final FindRideUseCase findRideUseCase;
    private final ListRidesUseCase listRidesUseCase;
    private final CompleteRideUseCase completeRideUseCase;
    private final CancelRideUseCase cancelRideUseCase;

    public RideController(
            CreateRideUseCase createRideUseCase,
            UpdateRideUseCase updateRideUseCase,
            DeleteRideUseCase deleteRideUseCase,
            FindRideUseCase findRideUseCase,
            ListRidesUseCase listRidesUseCase,
            CompleteRideUseCase completeRideUseCase,
            CancelRideUseCase cancelRideUseCase) {
        this.createRideUseCase = createRideUseCase;
        this.updateRideUseCase = updateRideUseCase;
        this.deleteRideUseCase = deleteRideUseCase;
        this.findRideUseCase = findRideUseCase;
        this.listRidesUseCase = listRidesUseCase;
        this.completeRideUseCase = completeRideUseCase;
        this.cancelRideUseCase = cancelRideUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a ride")
    public RideResponse create(
            Authentication authentication,
            @Valid @RequestBody RideRequest request) {
        return createRideUseCase.execute(authenticatedUserUuid(authentication), request);
    }

    @GetMapping
    @Operation(summary = "List rides")
    public List<RideResponse> list(Authentication authentication) {
        return listRidesUseCase.execute(authenticatedUserUuid(authentication));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a ride")
    public RideResponse find(
            Authentication authentication,
            @PathVariable UUID uuid) {
        return findRideUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a ride")
    public RideResponse update(
            Authentication authentication,
            @PathVariable UUID uuid,
            @Valid @RequestBody RideRequest request) {
        return updateRideUseCase.execute(authenticatedUserUuid(authentication), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a ride")
    public void delete(
            Authentication authentication,
            @PathVariable UUID uuid) {
        deleteRideUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    @PostMapping("/{uuid}/complete")
    @Operation(summary = "Complete a ride")
    public RideResponse complete(
            Authentication authentication,
            @PathVariable UUID uuid,
            @Valid @RequestBody CompleteRideRequest request) {
        return completeRideUseCase.execute(authenticatedUserUuid(authentication), uuid, request);
    }

    @PostMapping("/{uuid}/cancel")
    @Operation(summary = "Cancel a ride")
    public RideResponse cancel(
            Authentication authentication,
            @PathVariable UUID uuid) {
        return cancelRideUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    private UUID authenticatedUserUuid(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
