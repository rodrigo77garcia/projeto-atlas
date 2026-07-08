package com.atlas.domains.finance.api.controller;

import com.atlas.domains.finance.api.request.FinancialTransactionRequest;
import com.atlas.domains.finance.api.response.FinancialTransactionResponse;
import com.atlas.domains.finance.application.usecase.CreateFinancialTransactionUseCase;
import com.atlas.domains.finance.application.usecase.DeleteFinancialTransactionUseCase;
import com.atlas.domains.finance.application.usecase.FindFinancialTransactionUseCase;
import com.atlas.domains.finance.application.usecase.ListFinancialTransactionsUseCase;
import com.atlas.domains.finance.application.usecase.UpdateFinancialTransactionUseCase;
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
@RequestMapping("/api/v1/finance/transactions")
@Tag(name = "Financial Transactions")
@SecurityRequirement(name = "bearerAuth")
public class FinancialTransactionController {

    private final CreateFinancialTransactionUseCase createFinancialTransactionUseCase;
    private final UpdateFinancialTransactionUseCase updateFinancialTransactionUseCase;
    private final DeleteFinancialTransactionUseCase deleteFinancialTransactionUseCase;
    private final FindFinancialTransactionUseCase findFinancialTransactionUseCase;
    private final ListFinancialTransactionsUseCase listFinancialTransactionsUseCase;

    public FinancialTransactionController(
            CreateFinancialTransactionUseCase createFinancialTransactionUseCase,
            UpdateFinancialTransactionUseCase updateFinancialTransactionUseCase,
            DeleteFinancialTransactionUseCase deleteFinancialTransactionUseCase,
            FindFinancialTransactionUseCase findFinancialTransactionUseCase,
            ListFinancialTransactionsUseCase listFinancialTransactionsUseCase) {
        this.createFinancialTransactionUseCase = createFinancialTransactionUseCase;
        this.updateFinancialTransactionUseCase = updateFinancialTransactionUseCase;
        this.deleteFinancialTransactionUseCase = deleteFinancialTransactionUseCase;
        this.findFinancialTransactionUseCase = findFinancialTransactionUseCase;
        this.listFinancialTransactionsUseCase = listFinancialTransactionsUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a financial transaction")
    public FinancialTransactionResponse create(
            Authentication authentication,
            @Valid @RequestBody FinancialTransactionRequest request) {
        return createFinancialTransactionUseCase.execute(authenticatedUserUuid(authentication), request);
    }

    @GetMapping
    @Operation(summary = "List financial transactions")
    public List<FinancialTransactionResponse> list(Authentication authentication) {
        return listFinancialTransactionsUseCase.execute(authenticatedUserUuid(authentication));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Find a financial transaction")
    public FinancialTransactionResponse find(
            Authentication authentication,
            @PathVariable UUID uuid) {
        return findFinancialTransactionUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a financial transaction")
    public FinancialTransactionResponse update(
            Authentication authentication,
            @PathVariable UUID uuid,
            @Valid @RequestBody FinancialTransactionRequest request) {
        return updateFinancialTransactionUseCase.execute(authenticatedUserUuid(authentication), uuid, request);
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a financial transaction")
    public void delete(
            Authentication authentication,
            @PathVariable UUID uuid) {
        deleteFinancialTransactionUseCase.execute(authenticatedUserUuid(authentication), uuid);
    }

    private UUID authenticatedUserUuid(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
