package com.atlas.domains.finance.application.service;

import com.atlas.domains.finance.api.request.FinancialAccountRequest;
import com.atlas.domains.finance.api.response.FinancialAccountResponse;
import com.atlas.domains.finance.domain.entity.FinancialAccount;
import com.atlas.domains.finance.domain.repository.FinancialAccountRepository;
import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinancialAccountService {
    private final FinancialAccountRepository repository;
    public FinancialAccountService(FinancialAccountRepository repository) { this.repository=repository; }
    @Transactional(readOnly=true) public List<FinancialAccountResponse> list(UUID userUuid) {
        return repository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid).stream().map(this::response).toList(); }
    @Transactional public FinancialAccountResponse create(UUID userUuid, FinancialAccountRequest request) {
        ensureUnique(userUuid, request.name(), null); Instant now=Instant.now(); FinancialAccount value=new FinancialAccount();
        value.setUuid(UUID.randomUUID()); value.setUserUuid(userUuid); value.setActive(true); value.setCreatedAt(now);
        apply(value,request); value.setUpdatedAt(now); return response(repository.save(value)); }
    @Transactional public FinancialAccountResponse update(UUID userUuid, UUID uuid, FinancialAccountRequest request) {
        FinancialAccount value=require(userUuid,uuid); ensureUnique(userUuid,request.name(),uuid); apply(value,request);
        value.setUpdatedAt(Instant.now()); return response(repository.save(value)); }
    @Transactional public void delete(UUID userUuid, UUID uuid) { FinancialAccount value=require(userUuid,uuid);
        value.setActive(false); value.setUpdatedAt(Instant.now()); repository.save(value); }
    private FinancialAccount require(UUID userUuid,UUID uuid){return repository.findByUuidAndUserUuid(uuid,userUuid)
        .orElseThrow(()->new BusinessException(ErrorCode.VALIDATION_001,HttpStatus.NOT_FOUND,"Financial account was not found."));}
    private void ensureUnique(UUID userUuid,String name,UUID uuid){boolean exists=uuid==null?
        repository.existsByUserUuidAndNameIgnoreCaseAndActiveTrue(userUuid,name.trim()):
        repository.existsByUserUuidAndNameIgnoreCaseAndActiveTrueAndUuidNot(userUuid,name.trim(),uuid);
        if(exists)throw new BusinessException(ErrorCode.VALIDATION_001,HttpStatus.CONFLICT,"An active account with this name already exists.");}
    private void apply(FinancialAccount value,FinancialAccountRequest request){value.setName(request.name().trim());
        value.setType(request.type());value.setCurrency(request.currency());value.setInitialBalance(request.initialBalance());
        value.setCurrentBalance(request.currentBalance());}
    private FinancialAccountResponse response(FinancialAccount v){return new FinancialAccountResponse(v.getUuid(),v.getName(),
        v.getType(),v.getCurrency(),v.getInitialBalance(),v.getCurrentBalance(),v.getActive(),v.getCreatedAt(),v.getUpdatedAt());}
}
