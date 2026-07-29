package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, UUID> {
    Optional<FinancialAccount> findByUuidAndUserUuid(UUID uuid, UUID userUuid);
    List<FinancialAccount> findByUserUuidAndActiveTrueOrderByNameAsc(UUID userUuid);
    boolean existsByUserUuidAndNameIgnoreCaseAndActiveTrue(UUID userUuid, String name);
    boolean existsByUserUuidAndNameIgnoreCaseAndActiveTrueAndUuidNot(UUID userUuid, String name, UUID uuid);
}
