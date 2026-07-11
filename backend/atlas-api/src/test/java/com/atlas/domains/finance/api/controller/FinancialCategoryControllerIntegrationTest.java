package com.atlas.domains.finance.api.controller;

import com.atlas.domains.finance.application.listener.RideCompletedFinanceListener;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class FinancialCategoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinancialCategoryRepository financialCategoryRepository;

    @Test
    void requiresJwtForFinancialCategoryEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/finance/categories"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsFinancialCategoryEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/finance/categories']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/finance/categories/{uuid}']").exists());
    }

    @Test
    void createsListsUpdatesFindsAndSoftDeletesCategory() throws Exception {
        String token = registerAndLogin("finance-" + UUID.randomUUID() + "@example.com", "strong-password");
        String categoryName = "Fuel " + UUID.randomUUID();

        String createResponse = mockMvc.perform(post("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryPayload(categoryName, "EXPENSE")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.name").value(categoryName))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt", not(blankOrNullString())))
                .andExpect(jsonPath("$.updatedAt", not(blankOrNullString())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String categoryUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(categoryUuid));

        mockMvc.perform(get("/api/v1/finance/categories/{uuid}", categoryUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(categoryUuid))
                .andExpect(jsonPath("$.name").value(categoryName));

        String updatedName = "Maintenance " + UUID.randomUUID();
        mockMvc.perform(put("/api/v1/finance/categories/{uuid}", categoryUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryPayload(updatedName, "EXPENSE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(categoryUuid))
                .andExpect(jsonPath("$.name").value(updatedName))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(delete("/api/v1/finance/categories/{uuid}", categoryUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/finance/categories/{uuid}", categoryUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(categoryUuid))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsDuplicatedCategoryNameForSameUser() throws Exception {
        String token = registerAndLogin("duplicate-" + UUID.randomUUID() + "@example.com", "strong-password");
        String categoryName = "Duplicate " + UUID.randomUUID();

        mockMvc.perform(post("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryPayload(categoryName, "INCOME")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryPayload(categoryName.toLowerCase(), "INCOME")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("FINANCE_001"));
    }

    @Test
    void allowsManualCategoryWithSameNameAsTechnicalCategory() throws Exception {
        String token = registerAndLogin("manual-technical-" + UUID.randomUUID() + "@example.com", "strong-password");
        UUID userUuid = UUID.fromString(currentUserUuid(token));
        financialCategoryRepository.save(technicalCategory(userUuid, "Driver Ride Income"));

        mockMvc.perform(post("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryPayload("Driver Ride Income", "INCOME")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Driver Ride Income"));
    }

    @Test
    void doesNotUpdateTechnicalCategoryThroughCrud() throws Exception {
        String token = registerAndLogin("update-technical-" + UUID.randomUUID() + "@example.com", "strong-password");
        UUID userUuid = UUID.fromString(currentUserUuid(token));
        FinancialCategory technicalCategory = financialCategoryRepository.save(
                technicalCategory(userUuid, "Driver Ride Income"));

        mockMvc.perform(put("/api/v1/finance/categories/{uuid}", technicalCategory.getUuid())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryPayload("Changed", "EXPENSE")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FINANCE_005"));
    }

    @Test
    void doesNotSoftDeleteTechnicalCategoryThroughCrud() throws Exception {
        String token = registerAndLogin("delete-technical-" + UUID.randomUUID() + "@example.com", "strong-password");
        UUID userUuid = UUID.fromString(currentUserUuid(token));
        FinancialCategory technicalCategory = financialCategoryRepository.save(
                technicalCategory(userUuid, "Driver Ride Income"));

        mockMvc.perform(delete("/api/v1/finance/categories/{uuid}", technicalCategory.getUuid())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FINANCE_005"));
    }

    @Test
    void validatesRequiredFields() throws Exception {
        String token = registerAndLogin("validation-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "type": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    private String registerAndLogin(String email, String password) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Atlas User",
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isCreated());

        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", not(blankOrNullString())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return loginResponse.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String currentUserUuid(String token) throws Exception {
        String response = mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private FinancialCategory technicalCategory(UUID userUuid, String name) {
        Instant now = Instant.now();
        FinancialCategory category = new FinancialCategory();
        category.setUuid(UUID.randomUUID());
        category.setUserUuid(userUuid);
        category.setName(name);
        category.setType(CategoryType.INCOME);
        category.setDescription("Technical category");
        category.setIcon("car");
        category.setColor("#2563EB");
        category.setTechnicalCode(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);
        category.setActive(true);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        return category;
    }

    private String categoryPayload(String name, String type) {
        return """
                {
                  "name": "%s",
                  "type": "%s",
                  "description": "Category description",
                  "icon": "category",
                  "color": "#3366FF"
                }
                """.formatted(name, type);
    }
}
