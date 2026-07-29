package com.atlas.domains.driver.api.controller;

import com.atlas.domains.driver.api.request.DriverProfileRequest;
import com.atlas.domains.driver.api.response.DriverProfileResponse;
import com.atlas.domains.driver.application.usecase.GetDriverProfileUseCase;
import com.atlas.domains.driver.application.usecase.SaveDriverProfileUseCase;
import com.atlas.platform.security.AuthenticatedUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/driver/profile")
public class DriverProfileController {
    private final GetDriverProfileUseCase getUseCase; private final SaveDriverProfileUseCase saveUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    public DriverProfileController(GetDriverProfileUseCase getUseCase, SaveDriverProfileUseCase saveUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.getUseCase = getUseCase; this.saveUseCase = saveUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }
    @GetMapping public ResponseEntity<DriverProfileResponse> get() {
        return getUseCase.execute(authenticatedUserProvider.currentUserUuid())
            .map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }
    @PutMapping public DriverProfileResponse save(@Valid @RequestBody DriverProfileRequest request) {
        return saveUseCase.execute(authenticatedUserProvider.currentUserUuid(), request);
    }
}
