package com.atlas.domains.driver.api.controller;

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
class DriverPlatformControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresJwtForDriverPlatformEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/driver/platforms"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsDriverPlatformEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/driver/platforms']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/platforms/{uuid}']").exists());
    }

    @Test
    void createsListsUpdatesFindsAndSoftDeletesDriverPlatform() throws Exception {
        String token = registerAndLogin("platform-" + UUID.randomUUID() + "@example.com", "strong-password");

        String createResponse = mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("  Uber  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.name").value("Uber"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt", not(blankOrNullString())))
                .andExpect(jsonPath("$.updatedAt", not(blankOrNullString())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String platformUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(platformUuid));

        mockMvc.perform(get("/api/v1/driver/platforms/{uuid}", platformUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(platformUuid))
                .andExpect(jsonPath("$.name").value("Uber"));

        mockMvc.perform(put("/api/v1/driver/platforms/{uuid}", platformUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("99")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(platformUuid))
                .andExpect(jsonPath("$.name").value("99"))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(delete("/api/v1/driver/platforms/{uuid}", platformUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/driver/platforms/{uuid}", platformUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(platformUuid))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsDuplicatedPlatformNameForSameUser() throws Exception {
        String token = registerAndLogin("duplicate-platform-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("Uber")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("uber")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("DRIVER_003"));
    }

    @Test
    void allowsSamePlatformNameForDifferentUsers() throws Exception {
        String firstToken = registerAndLogin("first-platform-" + UUID.randomUUID() + "@example.com", "strong-password");
        String secondToken = registerAndLogin("second-platform-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + firstToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("Uber")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + secondToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("Uber")))
                .andExpect(status().isCreated());
    }

    @Test
    void validatesPlatformName() throws Exception {
        String token = registerAndLogin("platform-validation-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void rejectsTrimmedPlatformNameWithLessThanTwoCharacters() throws Exception {
        String token = registerAndLogin("platform-trim-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload(" A ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void isolatesDriverPlatformsByAuthenticatedUser() throws Exception {
        String ownerToken = registerAndLogin("platform-owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("platform-other-" + UUID.randomUUID() + "@example.com", "strong-password");

        String createResponse = mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(platformPayload("Owner Platform")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String platformUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/driver/platforms/{uuid}", platformUuid)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DRIVER_004"));

        mockMvc.perform(get("/api/v1/driver/platforms")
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

    private String platformPayload(String name) {
        return """
                {
                  "name": "%s"
                }
                """.formatted(name);
    }
}
