package com.atlas.domains.finance.application.listener;

import com.atlas.domains.driver.application.event.FuelRegisteredEvent;
import com.atlas.domains.driver.application.event.MaintenanceRegisteredEvent;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import com.atlas.platform.exception.ValidationException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DriverExpenseFinanceListener {

    public static final String DRIVER_FUEL_EXPENSE_CODE = "DRIVER_FUEL_EXPENSE";
    public static final String DRIVER_MAINTENANCE_EXPENSE_CODE = "DRIVER_MAINTENANCE_EXPENSE";
    public static final String FUEL_REFERENCE_TYPE = "FUEL";
    public static final String MAINTENANCE_REFERENCE_TYPE = "MAINTENANCE";

    private final FinancialCategoryRepository categoryRepository;
    private final FinancialTransactionRepository transactionRepository;

    public DriverExpenseFinanceListener(
            FinancialCategoryRepository categoryRepository,
            FinancialTransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void on(FuelRegisteredEvent event) {
        createExpense(event.eventId(), event.userUuid(), event.fuelRecordUuid(),
                event.amount(), event.occurredAt(), FUEL_REFERENCE_TYPE,
                DRIVER_FUEL_EXPENSE_CODE, "Driver Fuel", "Fuel expense from record ");
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void on(MaintenanceRegisteredEvent event) {
        createExpense(event.eventId(), event.userUuid(), event.maintenanceRecordUuid(),
                event.amount(), event.occurredAt(), MAINTENANCE_REFERENCE_TYPE,
                DRIVER_MAINTENANCE_EXPENSE_CODE, "Driver Maintenance",
                "Maintenance expense from record ");
    }

    private void createExpense(
            UUID eventId,
            UUID userUuid,
            UUID referenceUuid,
            BigDecimal amount,
            Instant occurredAt,
            String referenceType,
            String technicalCode,
            String categoryName,
            String descriptionPrefix) {
        if (transactionRepository.existsByUserUuidAndSourceReferenceTypeAndSourceReferenceUuid(
                userUuid, referenceType, referenceUuid)) {
            return;
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Driver expense amount must be positive.");
        }
        FinancialCategory category = resolveCategory(userUuid, technicalCode, categoryName);
        Instant now = Instant.now();
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setUuid(UUID.randomUUID());
        transaction.setUserUuid(userUuid);
        transaction.setCategoryUuid(category.getUuid());
        transaction.setAmount(amount);
        transaction.setType(TransactionType.EXPENSE);
        transaction.setSource(TransactionSource.DRIVER);
        transaction.setOccurredAt(occurredAt);
        transaction.setDescription(descriptionPrefix + referenceUuid);
        transaction.setSourceReferenceType(referenceType);
        transaction.setSourceReferenceUuid(referenceUuid);
        transaction.setSourceEventId(eventId);
        transaction.setActive(true);
        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);
        transactionRepository.save(transaction);
    }

    private FinancialCategory resolveCategory(UUID userUuid, String code, String name) {
        return categoryRepository.findByUserUuidAndTechnicalCode(userUuid, code)
                .map(category -> ensureCategory(category, code))
                .orElseGet(() -> categoryRepository.save(newCategory(userUuid, code, name)));
    }

    private FinancialCategory ensureCategory(FinancialCategory category, String code) {
        boolean changed = false;
        if (category.getType() != CategoryType.EXPENSE) {
            category.setType(CategoryType.EXPENSE);
            changed = true;
        }
        if (!Boolean.TRUE.equals(category.getActive())) {
            category.setActive(true);
            changed = true;
        }
        if (!code.equals(category.getTechnicalCode())) {
            category.setTechnicalCode(code);
            changed = true;
        }
        if (changed) {
            category.setUpdatedAt(Instant.now());
            return categoryRepository.save(category);
        }
        return category;
    }

    private FinancialCategory newCategory(UUID userUuid, String code, String name) {
        Instant now = Instant.now();
        FinancialCategory category = new FinancialCategory();
        category.setUuid(UUID.randomUUID());
        category.setUserUuid(userUuid);
        category.setName(name);
        category.setType(CategoryType.EXPENSE);
        category.setDescription("Technical category managed by Driver integration.");
        category.setIcon("car-repair");
        category.setColor("#DC2626");
        category.setTechnicalCode(code);
        category.setActive(true);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        return category;
    }
}
