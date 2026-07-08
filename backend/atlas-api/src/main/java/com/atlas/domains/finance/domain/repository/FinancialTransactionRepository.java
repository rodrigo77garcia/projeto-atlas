package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, UUID> {

    Optional<FinancialTransaction> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    List<FinancialTransaction> findByUserUuidAndActiveTrueOrderByOccurredAtDesc(UUID userUuid);
}
