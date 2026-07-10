package com.atlas.domains.finance.api.controller;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class FinancialAnalyticsControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresJwtForFinancialAnalyticsEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/finance/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsFinancialAnalyticsEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/finance/summary']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/finance/summary/categories']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/finance/summary/monthly']").exists());
    }

    @Test
    void returnsZeroSummaryAndEmptyGroupsWhenThereAreNoTransactions() throws Exception {
        String token = registerAndLogin("empty-summary-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(get("/api/v1/finance/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(0.0))
                .andExpect(jsonPath("$.totalExpense").value(0.0))
                .andExpect(jsonPath("$.netBalance").value(0.0));

        mockMvc.perform(get("/api/v1/finance/summary/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/finance/summary/monthly")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void summarizesIncomeExpenseCategoriesAndMonthlyEvolution() throws Exception {
        String token = registerAndLogin("analytics-" + UUID.randomUUID() + "@example.com", "strong-password");
        String expenseCategoryUuid = createCategory(token, "Analytics Expense " + UUID.randomUUID(), "EXPENSE");
        String incomeCategoryUuid = createCategory(token, "Analytics Income " + UUID.randomUUID(), "INCOME");

        createTransaction(token, incomeCategoryUuid, "500.00", "INCOME", "2026-01-10T12:00:00Z", "January income");
        createTransaction(token, expenseCategoryUuid, "120.00", "EXPENSE", "2026-01-12T12:00:00Z", "January expense");
        createTransaction(token, incomeCategoryUuid, "300.00", "INCOME", "2026-02-10T12:00:00Z", "February income");
        createTransaction(token, expenseCategoryUuid, "80.00", "EXPENSE", "2026-02-12T12:00:00Z", "February expense");

        mockMvc.perform(get("/api/v1/finance/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(800.0))
                .andExpect(jsonPath("$.totalExpense").value(200.0))
                .andExpect(jsonPath("$.netBalance").value(600.0));

        mockMvc.perform(get("/api/v1/finance/summary/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].categoryUuid", hasItems(expenseCategoryUuid, incomeCategoryUuid)))
                .andExpect(jsonPath("$[*].categoryType", hasItems("EXPENSE", "INCOME")))
                .andExpect(jsonPath("$[*].amount", hasItems(200.0, 800.0)));

        mockMvc.perform(get("/api/v1/finance/summary/monthly")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].month").value("2026-01"))
                .andExpect(jsonPath("$[0].income").value(500.0))
                .andExpect(jsonPath("$[0].expense").value(120.0))
                .andExpect(jsonPath("$[0].netBalance").value(380.0))
                .andExpect(jsonPath("$[1].month").value("2026-02"))
                .andExpect(jsonPath("$[1].income").value(300.0))
                .andExpect(jsonPath("$[1].expense").value(80.0))
                .andExpect(jsonPath("$[1].netBalance").value(220.0));
    }

    @Test
    void preservesUserIsolationInAnalytics() throws Exception {
        String ownerToken = registerAndLogin("analytics-owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("analytics-other-" + UUID.randomUUID() + "@example.com", "strong-password");
        String incomeCategoryUuid = createCategory(ownerToken, "Owner Analytics Income " + UUID.randomUUID(), "INCOME");

        createTransaction(ownerToken, incomeCategoryUuid, "250.00", "INCOME", "2026-03-10T12:00:00Z", "Owner income");

        mockMvc.perform(get("/api/v1/finance/summary")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(0.0))
                .andExpect(jsonPath("$.totalExpense").value(0.0))
                .andExpect(jsonPath("$.netBalance").value(0.0));

        mockMvc.perform(get("/api/v1/finance/summary/categories")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/finance/summary/monthly")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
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

    private String createCategory(String token, String name, String type) throws Exception {
        String response = mockMvc.perform(post("/api/v1/finance/categories")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "type": "%s",
                                  "description": "Analytics category",
                                  "icon": "category",
                                  "color": "#3366FF"
                                }
                                """.formatted(name, type)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private void createTransaction(
            String token,
            String categoryUuid,
            String amount,
            String type,
            String occurredAt,
            String description) throws Exception {
        mockMvc.perform(post("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryUuid": "%s",
                                  "amount": %s,
                                  "type": "%s",
                                  "source": "MANUAL",
                                  "occurredAt": "%s",
                                  "description": "%s"
                                }
                                """.formatted(categoryUuid, amount, type, occurredAt, description)))
                .andExpect(status().isCreated());
    }
}
