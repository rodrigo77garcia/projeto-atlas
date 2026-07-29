package com.atlas.domains.finance.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.atlas.domains.finance.api.request.FinancialAccountRequest;
import com.atlas.domains.finance.domain.entity.FinancialAccount;
import com.atlas.domains.finance.domain.model.AccountType;
import com.atlas.domains.finance.domain.repository.FinancialAccountRepository;
import com.atlas.platform.exception.BusinessException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FinancialAccountServiceTest {
    @Mock private FinancialAccountRepository repository;
    private FinancialAccountService service;
    private UUID userUuid;

    @BeforeEach void setUp() {
        service = new FinancialAccountService(repository);
        userUuid = UUID.randomUUID();
    }

    @Test void createsAccountOwnedByAuthenticatedUser() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var response = service.create(userUuid, request("Main account"));
        assertEquals("Main account", response.name());
        var captor = ArgumentCaptor.forClass(FinancialAccount.class);
        verify(repository).save(captor.capture());
        assertEquals(userUuid, captor.getValue().getUserUuid());
    }

    @Test void rejectsDuplicateActiveName() {
        when(repository.existsByUserUuidAndNameIgnoreCaseAndActiveTrue(userUuid, "Main account")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.create(userUuid, request("Main account")));
    }

    @Test void listsOnlyRepositoryScopeForUser() {
        when(repository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid)).thenReturn(List.of(entity()));
        assertEquals(1, service.list(userUuid).size());
        verify(repository).findByUserUuidAndActiveTrueOrderByNameAsc(userUuid);
    }

    @Test void softDeletesOwnedAccount() {
        var uuid = UUID.randomUUID(); var account = entity(); account.setUuid(uuid);
        when(repository.findByUuidAndUserUuid(uuid, userUuid)).thenReturn(Optional.of(account));
        service.delete(userUuid, uuid);
        assertFalse(account.getActive());
        verify(repository).save(account);
    }

    @Test void cannotDeleteAnotherUsersAccount() {
        var uuid = UUID.randomUUID();
        when(repository.findByUuidAndUserUuid(uuid, userUuid)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.delete(userUuid, uuid));
    }

    private FinancialAccountRequest request(String name) {
        return new FinancialAccountRequest(name, AccountType.CHECKING, "BRL", BigDecimal.ZERO, BigDecimal.TEN);
    }
    private FinancialAccount entity() {
        var value = new FinancialAccount(); value.setUuid(UUID.randomUUID()); value.setUserUuid(userUuid);
        value.setName("Main account"); value.setType(AccountType.CHECKING); value.setCurrency("BRL");
        value.setInitialBalance(BigDecimal.ZERO); value.setCurrentBalance(BigDecimal.TEN); value.setActive(true);
        value.setCreatedAt(java.time.Instant.now()); value.setUpdatedAt(java.time.Instant.now()); return value;
    }
}
