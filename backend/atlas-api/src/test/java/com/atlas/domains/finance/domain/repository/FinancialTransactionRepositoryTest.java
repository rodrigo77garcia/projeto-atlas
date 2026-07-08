package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
class FinancialTransactionRepositoryTest {

    @Autowired
    private FinancialTransactionRepository financialTransactionRepository;

    @Test
    void savesAndFindsTransactionByUser() {
        UUID userUuid = UUID.randomUUID();
        FinancialTransaction transaction = transaction(userUuid, UUID.randomUUID(), true);

        financialTransactionRepository.save(transaction);

        assertThat(financialTransactionRepository.findByUuidAndUserUuid(transaction.getUuid(), userUuid))
                .isPresent();
        assertThat(financialTransactionRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid))
                .hasSize(1);
    }

    @Test
    void listsOnlyActiveTransactionsByDefault() {
        UUID userUuid = UUID.randomUUID();
        FinancialTransaction activeTransaction = transaction(userUuid, UUID.randomUUID(), true);
        FinancialTransaction inactiveTransaction = transaction(userUuid, UUID.randomUUID(), false);

        financialTransactionRepository.save(activeTransaction);
        financialTransactionRepository.save(inactiveTransaction);

        assertThat(financialTransactionRepository.findByUserUuidAndActiveTrueOrderByOccurredAtDesc(userUuid))
                .extracting(FinancialTransaction::getUuid)
                .containsExactly(activeTransaction.getUuid());
    }

    private FinancialTransaction transaction(UUID userUuid, UUID categoryUuid, boolean active) {
        Instant now = Instant.now();
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setUuid(UUID.randomUUID());
        transaction.setUserUuid(userUuid);
        transaction.setCategoryUuid(categoryUuid);
        transaction.setAmount(new BigDecimal("25.00"));
        transaction.setType(TransactionType.EXPENSE);
        transaction.setSource(TransactionSource.MANUAL);
        transaction.setOccurredAt(now);
        transaction.setDescription("Repository test transaction");
        transaction.setActive(active);
        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);
        return transaction;
    }
}
