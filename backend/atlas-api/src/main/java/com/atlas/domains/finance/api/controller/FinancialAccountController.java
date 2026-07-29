package com.atlas.domains.finance.api.controller;

import com.atlas.domains.finance.api.request.FinancialAccountRequest;
import com.atlas.domains.finance.api.response.FinancialAccountResponse;
import com.atlas.domains.finance.application.service.FinancialAccountService;
import com.atlas.platform.security.AuthenticatedUserProvider;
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

@RestController @RequestMapping("/api/v1/finance/accounts")
public class FinancialAccountController {
    private final FinancialAccountService service; private final AuthenticatedUserProvider user;
    public FinancialAccountController(FinancialAccountService service,AuthenticatedUserProvider user){this.service=service;this.user=user;}
    @GetMapping public List<FinancialAccountResponse> list(){return service.list(user.currentUserUuid());}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public FinancialAccountResponse create(
        @Valid @RequestBody FinancialAccountRequest request){return service.create(user.currentUserUuid(),request);}
    @PutMapping("/{uuid}") public FinancialAccountResponse update(@PathVariable UUID uuid,
        @Valid @RequestBody FinancialAccountRequest request){return service.update(user.currentUserUuid(),uuid,request);}
    @DeleteMapping("/{uuid}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID uuid){service.delete(user.currentUserUuid(),uuid);}
}
