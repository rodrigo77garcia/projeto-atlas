package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, UUID> {

    Optional<FinancialTransaction> findByUuidAndUserUuid(UUID uuid, UUID userUuid);

    Optional<FinancialTransaction> findBySourceReferenceTypeAndSourceReferenceUuid(
            String sourceReferenceType,
            UUID sourceReferenceUuid);

    boolean existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
            UUID userUuid,
            String sourceReferenceType,
            UUID sourceReferenceUuid);

    List<FinancialTransaction> findByUserUuidAndActiveTrueOrderByOccurredAtDesc(UUID userUuid);

    @Query(value = """
            SELECT
                COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) AS "totalIncome",
                COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS "totalExpense"
            FROM atlas.financial_transaction
            WHERE user_uuid = :userUuid
              AND active = true
            """, nativeQuery = true)
    FinancialSummaryProjection summarizeByUserUuid(@Param("userUuid") UUID userUuid);

    @Query("""
            SELECT
                t.categoryUuid AS categoryUuid,
                c.name AS categoryName,
                c.type AS categoryType,
                COALESCE(SUM(t.amount), 0) AS amount
            FROM FinancialTransaction t, FinancialCategory c
            WHERE c.uuid = t.categoryUuid
              AND t.userUuid = :userUuid
              AND t.active = true
              AND c.userUuid = :userUuid
            GROUP BY t.categoryUuid, c.name, c.type
            ORDER BY c.name ASC
            """)
    List<CategorySummaryProjection> summarizeCategoriesByUserUuid(@Param("userUuid") UUID userUuid);

    @Query("""
            SELECT
                YEAR(t.occurredAt) AS year,
                MONTH(t.occurredAt) AS monthNumber,
                COALESCE(SUM(CASE WHEN t.type = com.atlas.domains.finance.domain.model.TransactionType.INCOME THEN t.amount ELSE 0 END), 0) AS income,
                COALESCE(SUM(CASE WHEN t.type = com.atlas.domains.finance.domain.model.TransactionType.EXPENSE THEN t.amount ELSE 0 END), 0) AS expense
            FROM FinancialTransaction t
            WHERE t.userUuid = :userUuid
              AND t.active = true
            GROUP BY YEAR(t.occurredAt), MONTH(t.occurredAt)
            ORDER BY YEAR(t.occurredAt), MONTH(t.occurredAt) ASC
            """)
    List<MonthlySummaryProjection> summarizeMonthlyByUserUuid(@Param("userUuid") UUID userUuid);

    interface FinancialSummaryProjection {
        BigDecimal getTotalIncome();

        BigDecimal getTotalExpense();
    }

    interface CategorySummaryProjection {
        UUID getCategoryUuid();

        String getCategoryName();

        com.atlas.domains.finance.domain.model.CategoryType getCategoryType();

        BigDecimal getAmount();
    }

    interface MonthlySummaryProjection {
        Integer getYear();

        Integer getMonthNumber();

        BigDecimal getIncome();

        BigDecimal getExpense();
    }
}
