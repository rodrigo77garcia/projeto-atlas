package com.atlas.domains.finance.api.controller;

import com.atlas.domains.finance.api.request.FinancialCategoryRequest;
import com.atlas.domains.finance.api.response.FinancialCategoryResponse;
import com.atlas.domains.finance.application.usecase.CreateFinancialCategoryUseCase;
import com.atlas.domains.finance.application.usecase.DeleteFinancialCategoryUseCase;
import com.atlas.domains.finance.application.usecase.FindFinancialCategoryUseCase;
import com.atlas.domains.finance.application.usecase.ListFinancialCategoriesUseCase;
import com.atlas.domains.finance.application.usecase.UpdateFinancialCategoryUseCase;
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
@RequestMapping("/api/v1/finance/categories")
@Tag(name = "Financial Categories")
@SecurityRequirement(name = "bearerAuth")
public class FinancialCategoryController {

    private final CreateFinancialCategoryUseCase createFinancialCategoryUseCase;
    private final UpdateFinancialCategoryUseCase updateFinancialCategoryUseCase;
    private final DeleteFinancialCategoryUseCase deleteFinancialCategoryUseCase;
    private final FindFinancialCategoryUseCase findFinancialCategoryUseCase;
    private final ListFinancialCategoriesUseCase listFinancialCategoriesUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public FinancialCategoryController(
            CreateFinancialCategoryUseCase createFinancialCategoryUseCase,
            UpdateFinancialCategoryUseCase updateFinancialCategoryUseCase,
            DeleteFinancialCategoryUseCase deleteFinancialCategoryUseCase,
            FindFinancialCategoryUseCase findFinancialCategoryUseCase,
            ListFinancialCategoriesUseCase listFinancialCategoriesUseCase,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.createFinancialCategoryUseCase = createFinancialCategoryUseCase;
        this.updateFinancialCategoryUseCase = updateFinancialCategoryUseCase;
        this.deleteFinancialCategoryUseCase = deleteFinancialCategoryUseCase;
        this.findFinancialCategoryUseCase = findFinancialCategoryUseCase;
        this.listFinancialCategoriesUseCase = listFinancialCategoriesUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a financial category")
    public FinancialCategoryResponse create(@Valid @RequestBody FinancialCategoryRequest request) {
        return createFinancialCategoryUseCase.execute(authenticatedUserProvider.currentUserUuid(), request);
    }

    @GetMapping
    @Operation(summary = "List financial categories")
    public List<FinancialCategoryResponse> list() {
        return listFinancialCategoriesUseCase.execute(authenticatedUserProvider.currentUserUuid());
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a financial category")
    public FinancialCategoryResponse find(@PathVariable UUID uuid) {
        return findFinancialCategoryUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a financial category")
    public FinancialCategoryResponse update(
            @PathVariable UUID uuid,
            @Valid @RequestBody FinancialCategoryRequest request) {
        return updateFinancialCategoryUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a financial category")
    public void delete(@PathVariable UUID uuid) {
        deleteFinancialCategoryUseCase.execute(authenticatedUserProvider.currentUserUuid(), uuid);
    }
}
