package com.atlas.domains.finance.domain.repository;

import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.model.CategoryType;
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
        assertThat(financialCategoryRepository.existsByUserUuidAndNameIgnoreCase(userUuid, "fuel"))
                .isTrue();
        assertThat(financialCategoryRepository.existsByUserUuidAndNameIgnoreCaseAndUuidNot(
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
