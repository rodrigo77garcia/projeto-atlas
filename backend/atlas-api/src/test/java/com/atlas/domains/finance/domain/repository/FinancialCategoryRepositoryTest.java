package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.application.listener.RideCompletedFinanceListener;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
class FinancialCategoryRepositoryTest {

    @Autowired
    private FinancialCategoryRepository financialCategoryRepository;

    @Test
    void savesAndFindsCategoryByUser() {
        UUID userUuid = UUID.randomUUID();
        FinancialCategory category = category(userUuid, "Fuel");

        financialCategoryRepository.save(category);

        assertThat(financialCategoryRepository.findByUuidAndUserUuid(category.getUuid(), userUuid))
                .isPresent();
        assertThat(financialCategoryRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid))
                .hasSize(1);
        assertThat(financialCategoryRepository.existsByUserUuidAndNameIgnoreCaseAndTechnicalCodeIsNull(
                userUuid,
                "fuel"))
                .isTrue();
        assertThat(financialCategoryRepository.existsByUserUuidAndNameIgnoreCaseAndTechnicalCodeIsNullAndUuidNot(
                userUuid,
                "Fuel",
                category.getUuid()))
                .isFalse();
    }

    @Test
    void listsOnlyActiveCategoriesByDefault() {
        UUID userUuid = UUID.randomUUID();
        FinancialCategory activeCategory = category(userUuid, "Fuel");
        FinancialCategory inactiveCategory = category(userUuid, "Maintenance");
        inactiveCategory.setActive(false);

        financialCategoryRepository.save(activeCategory);
        financialCategoryRepository.save(inactiveCategory);

        assertThat(financialCategoryRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid))
                .extracting(FinancialCategory::getName)
                .containsExactly("Fuel");
    }

    @Test
    void allowsManualAndTechnicalCategoriesWithSameName() {
        UUID userUuid = UUID.randomUUID();
        FinancialCategory manualCategory = category(userUuid, "Driver Ride Income");
        FinancialCategory technicalCategory = category(userUuid, "Driver Ride Income");
        technicalCategory.setTechnicalCode(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);
        technicalCategory.setType(CategoryType.INCOME);

        financialCategoryRepository.save(manualCategory);
        financialCategoryRepository.save(technicalCategory);

        assertThat(financialCategoryRepository.findByUserUuidAndTechnicalCode(
                userUuid,
                RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE)).isPresent();
        assertThat(financialCategoryRepository.findByUserUuidAndActiveTrueOrderByNameAsc(userUuid))
                .hasSize(2);
    }

    @Test
    void keepsTechnicalCodeUniqueByUser() {
        UUID userUuid = UUID.randomUUID();
        FinancialCategory firstCategory = category(userUuid, "Driver Ride Income");
        firstCategory.setTechnicalCode(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);
        FinancialCategory secondCategory = category(userUuid, "Another Driver Ride Income");
        secondCategory.setTechnicalCode(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);

        financialCategoryRepository.saveAndFlush(firstCategory);

        assertThatThrownBy(() -> financialCategoryRepository.saveAndFlush(secondCategory))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private FinancialCategory category(UUID userUuid, String name) {
        Instant now = Instant.now();
        FinancialCategory category = new FinancialCategory();
        category.setUuid(UUID.randomUUID());
        category.setUserUuid(userUuid);
        category.setName(name);
        category.setType(CategoryType.EXPENSE);
        category.setDescription("Test category");
        category.setIcon("fuel");
        category.setColor("#FFAA00");
        category.setActive(true);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        return category;
    }
}
