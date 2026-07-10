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
class VehicleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresJwtForVehicleEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/driver/vehicles"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsVehicleEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/driver/vehicles']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/vehicles/{uuid}']").exists());
    }

    @Test
    void createsListsUpdatesFindsAndSoftDeletesVehicle() throws Exception {
        String token = registerAndLogin("vehicle-" + UUID.randomUUID() + "@example.com", "strong-password");
        String plate = plate();

        String createResponse = mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiclePayload("Work Car", plate, "Toyota", "Corolla", 2020, 2021, "FLEX", "10.50")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.nickname").value("Work Car"))
                .andExpect(jsonPath("$.plate").value(plate))
                .andExpect(jsonPath("$.brand").value("Toyota"))
                .andExpect(jsonPath("$.model").value("Corolla"))
                .andExpect(jsonPath("$.manufactureYear").value(2020))
                .andExpect(jsonPath("$.modelYear").value(2021))
                .andExpect(jsonPath("$.fuelType").value("FLEX"))
                .andExpect(jsonPath("$.averageConsumptionKmPerLiter").value(10.50))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt", not(blankOrNullString())))
                .andExpect(jsonPath("$.updatedAt", not(blankOrNullString())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String vehicleUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(vehicleUuid));

        mockMvc.perform(get("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(vehicleUuid))
                .andExpect(jsonPath("$.nickname").value("Work Car"));

        mockMvc.perform(put("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiclePayload("Updated Car", plate, "Honda", "Civic", 2021, 2022, "GASOLINE", "11.20")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(vehicleUuid))
                .andExpect(jsonPath("$.nickname").value("Updated Car"))
                .andExpect(jsonPath("$.brand").value("Honda"))
                .andExpect(jsonPath("$.model").value("Civic"))
                .andExpect(jsonPath("$.fuelType").value("GASOLINE"))
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(delete("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(vehicleUuid))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsDuplicatedPlateForSameUser() throws Exception {
        String token = registerAndLogin("duplicate-vehicle-" + UUID.randomUUID() + "@example.com", "strong-password");
        String plate = plate();

        mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiclePayload("First Car", plate, "Toyota", "Corolla", 2020, 2021, "FLEX", "10.50")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiclePayload("Second Car", plate.toLowerCase(), "Honda", "Civic", 2021, 2022, "GASOLINE", "11.20")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("DRIVER_001"));
    }

    @Test
    void validatesVehicleFields() throws Exception {
        String token = registerAndLogin("vehicle-validation-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "",
                                  "brand": "",
                                  "model": "",
                                  "manufactureYear": 1949,
                                  "modelYear": 1949,
                                  "fuelType": null,
                                  "averageConsumptionKmPerLiter": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void rejectsModelYearBeforeManufactureYear() throws Exception {
        String token = registerAndLogin("vehicle-year-" + UUID.randomUUID() + "@example.com", "strong-password");

        mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiclePayload("Invalid Year", plate(), "Toyota", "Corolla", 2022, 2021, "FLEX", "10.50")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_001"));
    }

    @Test
    void isolatesVehiclesByAuthenticatedUser() throws Exception {
        String ownerToken = registerAndLogin("vehicle-owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("vehicle-other-" + UUID.randomUUID() + "@example.com", "strong-password");

        String createResponse = mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiclePayload("Owner Car", plate(), "Toyota", "Corolla", 2020, 2021, "FLEX", "10.50")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String vehicleUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/driver/vehicles/{uuid}", vehicleUuid)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DRIVER_002"));

        mockMvc.perform(get("/api/v1/driver/vehicles")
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

    private String vehiclePayload(
            String nickname,
            String plate,
            String brand,
            String model,
            int manufactureYear,
            int modelYear,
            String fuelType,
            String averageConsumptionKmPerLiter) {
        return """
                {
                  "nickname": "%s",
                  "plate": "%s",
                  "brand": "%s",
                  "model": "%s",
                  "manufactureYear": %d,
                  "modelYear": %d,
                  "fuelType": "%s",
                  "averageConsumptionKmPerLiter": %s
                }
                """.formatted(
                nickname,
                plate,
                brand,
                model,
                manufactureYear,
                modelYear,
                fuelType,
                averageConsumptionKmPerLiter);
    }

    private String plate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase();
    }
}
