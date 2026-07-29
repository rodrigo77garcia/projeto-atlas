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
class MaintenanceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresJwtForMaintenanceEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/driver/maintenance"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsMaintenanceEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/driver/maintenance']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/maintenance/{uuid}']").exists());
    }

    @Test
    void registersListsUpdatesFindsAndSoftDeletesMaintenanceRecord() throws Exception {
        String token = registerAndLogin("maintenance-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);

        String createResponse = mockMvc.perform(post("/api/v1/driver/maintenance")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenancePayload(vehicleUuid, "OIL_CHANGE", "Oil change", "180.00", "30000.00", "2026-07-10T13:00:00Z", "40000.00", "2026-10-10T13:00:00Z", "Trusted Workshop", "Synthetic oil")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.vehicleUuid").value(vehicleUuid))
                .andExpect(jsonPath("$.maintenanceType").value("OIL_CHANGE"))
                .andExpect(jsonPath("$.description").value("Oil change"))
                .andExpect(jsonPath("$.amount").value(180.00))
                .andExpect(jsonPath("$.odometerKm").value(30000.00))
                .andExpect(jsonPath("$.nextServiceOdometerKm").value(40000.00))
                .andExpect(jsonPath("$.workshop").value("Trusted Workshop"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String maintenanceUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/finance/transactions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].amount").value(180.00))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"))
                .andExpect(jsonPath("$[0].source").value("DRIVER"))
                .andExpect(jsonPath("$[0].description").value("Maintenance expense from record " + maintenanceUuid));

        mockMvc.perform(get("/api/v1/driver/maintenance")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(maintenanceUuid));

        mockMvc.perform(get("/api/v1/driver/maintenance/{uuid}", maintenanceUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(maintenanceUuid))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(put("/api/v1/driver/maintenance/{uuid}", maintenanceUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenancePayload(vehicleUuid, "BRAKES", "Brake pads", "450.00", "30100.00", "2026-07-11T13:00:00Z", "45000.00", "2026-11-10T13:00:00Z", "Updated Workshop", "Updated maintenance")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(maintenanceUuid))
                .andExpect(jsonPath("$.maintenanceType").value("BRAKES"))
                .andExpect(jsonPath("$.amount").value(450.00))
                .andExpect(jsonPath("$.notes").value("Updated maintenance"));

        mockMvc.perform(delete("/api/v1/driver/maintenance/{uuid}", maintenanceUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/driver/maintenance/{uuid}", maintenanceUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/driver/maintenance")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsInactiveVehicle() throws Exception {
        String token = registerAndLogin("maintenance-inactive-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);

        mockMvc.perform(delete("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/driver/maintenance")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenancePayload(vehicleUuid, "OIL_CHANGE", "Oil change", "180.00", "30000.00", "2026-07-10T13:00:00Z", "40000.00", "2026-10-10T13:00:00Z", "Trusted Workshop", "Inactive vehicle")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void rejectsInvalidNextServiceOdometer() throws Exception {
        String token = registerAndLogin("maintenance-next-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);

        mockMvc.perform(post("/api/v1/driver/maintenance")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenancePayload(vehicleUuid, "OIL_CHANGE", "Oil change", "180.00", "30000.00", "2026-07-10T13:00:00Z", "29999.00", "2026-10-10T13:00:00Z", "Trusted Workshop", "Invalid odometer")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void isolatesMaintenanceRecordsByAuthenticatedUser() throws Exception {
        String ownerToken = registerAndLogin("maintenance-owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("maintenance-other-" + UUID.randomUUID() + "@example.com", "strong-password");
        String maintenanceUuid = createMaintenanceRecord(ownerToken, createVehicle(ownerToken));

        mockMvc.perform(get("/api/v1/driver/maintenance/{uuid}", maintenanceUuid)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DRIVER_008"));

        mockMvc.perform(get("/api/v1/driver/maintenance")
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
                                  "nickname": "Maintenance Car",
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

    private String createMaintenanceRecord(String token, String vehicleUuid) throws Exception {
        String response = mockMvc.perform(post("/api/v1/driver/maintenance")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenancePayload(vehicleUuid, "OIL_CHANGE", "Oil change", "180.00", "30000.00", "2026-07-10T13:00:00Z", "40000.00", "2026-10-10T13:00:00Z", "Trusted Workshop", "Synthetic oil")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String maintenancePayload(
            String vehicleUuid,
            String maintenanceType,
            String description,
            String amount,
            String odometerKm,
            String occurredAt,
            String nextServiceOdometerKm,
            String nextServiceDate,
            String workshop,
            String notes) {
        return """
                {
                  "vehicleUuid": "%s",
                  "maintenanceType": "%s",
                  "description": "%s",
                  "amount": %s,
                  "odometerKm": %s,
                  "occurredAt": "%s",
                  "nextServiceOdometerKm": %s,
                  "nextServiceDate": "%s",
                  "workshop": "%s",
                  "notes": "%s"
                }
                """.formatted(
                vehicleUuid,
                maintenanceType,
                description,
                amount,
                odometerKm,
                occurredAt,
                nextServiceOdometerKm,
                nextServiceDate,
                workshop,
                notes);
    }

    private String plate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase();
    }
}
