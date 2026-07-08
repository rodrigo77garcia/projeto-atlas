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
class FinancialTransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresJwtForFinancialTransactionEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/finance/transactions"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsFinancialTransactionEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/finance/transactions']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/finance/transactions/{uuid}']").exists());
    }

    @Test
    void createsListsUpdatesFindsAndSoftDeletesTransaction() throws Exception {
        String token = registerAndLogin("transaction-" + UUID.randomUUID() + "@example.com", "strong-password");
        String categoryUuid = createCategory(token, "Fuel " + UUID.randomUUID(), "EXPENSE");

        String createResponse = mockMvc.perform(post("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionPayload(categoryUuid, "48.90", "EXPENSE", "MANUAL", "Fuel expense")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.categoryUuid").value(categoryUuid))
                .andExpect(jsonPath("$.amount").value(48.90))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.source").value("MANUAL"))
                .andExpect(jsonPath("$.description").value("Fuel expense"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String transactionUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(transactionUuid));

        mockMvc.perform(get("/api/v1/finance/transactions/{uuid}", transactionUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(transactionUuid));

        mockMvc.perform(put("/api/v1/finance/transactions/{uuid}", transactionUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionPayload(categoryUuid, "120.00", "EXPENSE", "MANUAL", "Updated expense")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(transactionUuid))
                .andExpect(jsonPath("$.amount").value(120.00))
                .andExpect(jsonPath("$.description").value("Updated expense"))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(delete("/api/v1/finance/transactions/{uuid}", transactionUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/finance/transactions/{uuid}", transactionUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(transactionUuid))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsTransactionWithMissingCategory() throws Exception {
        String token = registerAndLogin("missing-category-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionPayload(UUID.randomUUID().toString(), "10.00", "EXPENSE", "MANUAL", "Missing category")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FINANCE_002"));
    }

    @Test
    void rejectsTransactionWithInactiveCategory() throws Exception {
        String token = registerAndLogin("inactive-category-" + UUID.randomUUID() + "@example.com", "strong-password");
        String categoryUuid = createCategory(token, "Inactive " + UUID.randomUUID(), "EXPENSE");

        mockMvc.perform(delete("/api/v1/finance/categories/{uuid}", categoryUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionPayload(categoryUuid, "10.00", "EXPENSE", "MANUAL", "Inactive category")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FINANCE_004"));
    }

    @Test
    void rejectsInvalidAmount() throws Exception {
        String token = registerAndLogin("invalid-amount-" + UUID.randomUUID() + "@example.com", "strong-password");
        String categoryUuid = createCategory(token, "Invalid Amount " + UUID.randomUUID(), "EXPENSE");

        mockMvc.perform(post("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionPayload(categoryUuid, "0.00", "EXPENSE", "MANUAL", "Invalid amount")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void isolatesTransactionsByAuthenticatedUser() throws Exception {
        String ownerToken = registerAndLogin("owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("other-" + UUID.randomUUID() + "@example.com", "strong-password");
        String categoryUuid = createCategory(ownerToken, "Owner Category " + UUID.randomUUID(), "INCOME");

        String createResponse = mockMvc.perform(post("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionPayload(categoryUuid, "200.00", "INCOME", "MANUAL", "Owner income")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String transactionUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/finance/transactions/{uuid}", transactionUuid)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FINANCE_003"));

        mockMvc.perform(get("/api/v1/finance/transactions")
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
                                  "description": "Transaction category",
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

    private String transactionPayload(
            String categoryUuid,
            String amount,
            String type,
            String source,
            String description) {
        return """
                {
                  "categoryUuid": "%s",
                  "amount": %s,
                  "type": "%s",
                  "source": "%s",
                  "occurredAt": "2026-07-08T12:00:00Z",
                  "description": "%s"
                }
                """.formatted(categoryUuid, amount, type, source, description);
    }
}
