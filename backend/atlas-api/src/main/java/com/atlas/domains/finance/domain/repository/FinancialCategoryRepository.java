package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialCategory;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialCategoryRepository extends JpaRepository<FinancialCategory, UUID> {

    Optional<FinancialCategory> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    Optional<FinancialCategory> findByUserUuidAndTechnicalCode(UUID userUuid, String technicalCode);

    List<FinancialCategory> findByUserUuidAndActiveTrueOrderByNameAsc(UUID userUuid);

    boolean existsByUserUuidAndNameIgnoreCaseAndTechnicalCodeIsNull(UUID userUuid, String name);

    boolean existsByUserUuidAndNameIgnoreCaseAndTechnicalCodeIsNullAndUuidNot(UUID userUuid, String name, UUID uuid);
}
