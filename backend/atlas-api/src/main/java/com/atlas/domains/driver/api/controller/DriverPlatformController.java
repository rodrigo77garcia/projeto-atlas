package com.atlas.domains.driver.api.controller;

import com.atlas.domains.driver.api.request.DriverPlatformRequest;
import com.atlas.domains.driver.api.response.DriverPlatformResponse;
import com.atlas.domains.driver.application.usecase.CreateDriverPlatformUseCase;
import com.atlas.domains.driver.application.usecase.DeleteDriverPlatformUseCase;
import com.atlas.domains.driver.application.usecase.FindDriverPlatformUseCase;
import com.atlas.domains.driver.application.usecase.ListDriverPlatformsUseCase;
import com.atlas.domains.driver.application.usecase.UpdateDriverPlatformUseCase;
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
@RequestMapping("/api/v1/driver/platforms")
@Tag(name = "Driver Platforms")
@SecurityRequirement(name = "bearerAuth")
public class DriverPlatformController {

    private final CreateDriverPlatformUseCase createDriverPlatformUseCase;
    private final UpdateDriverPlatformUseCase updateDriverPlatformUseCase;
    private final DeleteDriverPlatformUseCase deleteDriverPlatformUseCase;
    private final FindDriverPlatformUseCase findDriverPlatformUseCase;
    private final ListDriverPlatformsUseCase listDriverPlatformsUseCase;

    public DriverPlatformController(
            CreateDriverPlatformUseCase createDriverPlatformUseCase,
            UpdateDriverPlatformUseCase updateDriverPlatformUseCase,
            DeleteDriverPlatformUseCase deleteDriverPlatformUseCase,
            FindDriverPlatformUseCase findDriverPlatformUseCase,
            ListDriverPlatformsUseCase listDriverPlatformsUseCase) {
        this.createDriverPlatformUseCase = createDriverPlatformUseCase;
        this.updateDriverPlatformUseCase = updateDriverPlatformUseCase;
        this.deleteDriverPlatformUseCase = deleteDriverPlatformUseCase;
        this.findDriverPlatformUseCase = findDriverPlatformUseCase;
        this.listDriverPlatformsUseCase = listDriverPlatformsUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a driver platform")
    public DriverPlatformResponse create(
            Authentication authentication,
            @Valid @RequestBody DriverPlatformRequest request) {
        return createDriverPlatformUseCase.execute(authenticatedUserUuid(authentication), request);
    }

    @GetMapping
    @Operation(summary = "List driver platforms")
    public List<DriverPlatformResponse> list(Authentication authentication) {
        return listDriverPlatformsUseCase.execute(authenticatedUserUuid(authentication));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a driver platform")
    public DriverPlatformResponse find(
            Authentication authentication,
            @PathVariable UUID uuid) {
        return findDriverPlatformUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a driver platform")
    public DriverPlatformResponse update(
            Authentication authentication,
            @PathVariable UUID uuid,
            @Valid @RequestBody DriverPlatformRequest request) {
        return updateDriverPlatformUseCase.execute(authenticatedUserUuid(authentication), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a driver platform")
    public void delete(
            Authentication authentication,
            @PathVariable UUID uuid) {
        deleteDriverPlatformUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    private UUID authenticatedUserUuid(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
