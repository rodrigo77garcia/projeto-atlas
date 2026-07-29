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
@ActiveProfiles("test")
class FuelControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresJwtForFuelEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/driver/fuel"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsFuelEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/driver/fuel']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/fuel/{uuid}']").exists());
    }

    @Test
    void registersListsUpdatesFindsAndSoftDeletesFuelRecord() throws Exception {
        String token = registerAndLogin("fuel-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);

        String createResponse = mockMvc.perform(post("/api/v1/driver/fuel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fuelPayload(vehicleUuid, "40.000", "5.500", "220.00", "30000.00", "2026-07-10T13:00:00Z", true, "Full tank")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.vehicleUuid").value(vehicleUuid))
                .andExpect(jsonPath("$.liters").value(40.000))
                .andExpect(jsonPath("$.pricePerLiter").value(5.500))
                .andExpect(jsonPath("$.totalAmount").value(220.00))
                .andExpect(jsonPath("$.odometerKm").value(30000.00))
                .andExpect(jsonPath("$.fullTank").value(true))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.notes").value("Full tank"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String fuelUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].amount").value(220.00))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"))
                .andExpect(jsonPath("$[0].source").value("DRIVER"))
                .andExpect(jsonPath("$[0].description").value("Fuel expense from record " + fuelUuid));

        mockMvc.perform(get("/api/v1/driver/fuel")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(fuelUuid));

        mockMvc.perform(get("/api/v1/driver/fuel/{uuid}", fuelUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(fuelUuid))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(put("/api/v1/driver/fuel/{uuid}", fuelUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fuelPayload(vehicleUuid, "30.000", "6.000", "180.00", "30100.00", "2026-07-11T13:00:00Z", false, "Updated fuel")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(fuelUuid))
                .andExpect(jsonPath("$.totalAmount").value(180.00))
                .andExpect(jsonPath("$.fullTank").value(false))
                .andExpect(jsonPath("$.notes").value("Updated fuel"));

        mockMvc.perform(delete("/api/v1/driver/fuel/{uuid}", fuelUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/driver/fuel/{uuid}", fuelUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/driver/fuel")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsInconsistentTotalAmount() throws Exception {
        String token = registerAndLogin("fuel-total-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);

        mockMvc.perform(post("/api/v1/driver/fuel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fuelPayload(vehicleUuid, "40.000", "5.500", "100.00", "30000.00", "2026-07-10T13:00:00Z", true, "Invalid total")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void rejectsInactiveVehicle() throws Exception {
        String token = registerAndLogin("fuel-inactive-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);

        mockMvc.perform(delete("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/driver/fuel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fuelPayload(vehicleUuid, "40.000", "5.500", "220.00", "30000.00", "2026-07-10T13:00:00Z", true, "Inactive vehicle")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void isolatesFuelRecordsByAuthenticatedUser() throws Exception {
        String ownerToken = registerAndLogin("fuel-owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("fuel-other-" + UUID.randomUUID() + "@example.com", "strong-password");
        String fuelUuid = createFuelRecord(ownerToken, createVehicle(ownerToken));

        mockMvc.perform(get("/api/v1/driver/fuel/{uuid}", fuelUuid)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DRIVER_007"));

        mockMvc.perform(get("/api/v1/driver/fuel")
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

    private String createVehicle(String token) throws Exception {
        String response = mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "Fuel Car",
                                  "plate": "%s",
                                  "brand": "Toyota",
                                  "model": "Corolla",
                                  "manufactureYear": 2020,
                                  "modelYear": 2021,
                                  "fuelType": "FLEX",
                                  "averageConsumptionKmPerLiter": 10.50
                                }
                                """.formatted(plate())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String createFuelRecord(String token, String vehicleUuid) throws Exception {
        String response = mockMvc.perform(post("/api/v1/driver/fuel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(fuelPayload(vehicleUuid, "40.000", "5.500", "220.00", "30000.00", "2026-07-10T13:00:00Z", true, "Full tank")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String fuelPayload(
            String vehicleUuid,
            String liters,
            String pricePerLiter,
            String totalAmount,
            String odometerKm,
            String occurredAt,
            boolean fullTank,
            String notes) {
        return """
                {
                  "vehicleUuid": "%s",
                  "liters": %s,
                  "pricePerLiter": %s,
                  "totalAmount": %s,
                  "odometerKm": %s,
                  "occurredAt": "%s",
                  "fullTank": %s,
                  "notes": "%s"
                }
                """.formatted(
                vehicleUuid,
                liters,
                pricePerLiter,
                totalAmount,
                odometerKm,
                occurredAt,
                fullTank,
                notes);
    }

    private String plate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase();
    }
}
