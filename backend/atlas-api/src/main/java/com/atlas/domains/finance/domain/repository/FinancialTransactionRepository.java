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

    @Query(value = """
            SELECT
                t.category_uuid AS "categoryUuid",
                c.name AS "categoryName",
                c.type AS "categoryType",
                COALESCE(SUM(t.amount), 0) AS "amount"
            FROM atlas.financial_transaction t
            JOIN atlas.financial_category c ON c.uuid = t.category_uuid
            WHERE t.user_uuid = :userUuid
              AND t.active = true
              AND c.user_uuid = :userUuid
            GROUP BY t.category_uuid, c.name, c.type
            ORDER BY c.name ASC
            """, nativeQuery = true)
    List<CategorySummaryProjection> summarizeCategoriesByUserUuid(@Param("userUuid") UUID userUuid);

    @Query(value = """
            SELECT
                TO_CHAR(DATE_TRUNC('month', occurred_at), 'YYYY-MM') AS "month",
                COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) AS "income",
                COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS "expense"
            FROM atlas.financial_transaction
            WHERE user_uuid = :userUuid
              AND active = true
            GROUP BY DATE_TRUNC('month', occurred_at)
            ORDER BY DATE_TRUNC('month', occurred_at) ASC
            """, nativeQuery = true)
    List<MonthlySummaryProjection> summarizeMonthlyByUserUuid(@Param("userUuid") UUID userUuid);

    interface FinancialSummaryProjection {
        BigDecimal getTotalIncome();

        BigDecimal getTotalExpense();
    }

    interface CategorySummaryProjection {
        UUID getCategoryUuid();

        String getCategoryName();

        String getCategoryType();

        BigDecimal getAmount();
    }

    interface MonthlySummaryProjection {
        String getMonth();

        BigDecimal getIncome();

        BigDecimal getExpense();
    }
}
