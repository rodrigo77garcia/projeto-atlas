package com.atlas.domains.driver.api.controller;

import com.atlas.domains.finance.application.listener.RideCompletedFinanceListener;
import com.atlas.domains.finance.domain.entity.FinancialCategory;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.CategoryType;
import com.atlas.domains.finance.domain.repository.FinancialCategoryRepository;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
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
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class RideControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinancialTransactionRepository financialTransactionRepository;

    @Autowired
    private FinancialCategoryRepository financialCategoryRepository;

    @Test
    void requiresJwtForRideEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/driver/rides"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("IDENTITY_003"));
    }

    @Test
    void swaggerListsRideEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/driver/rides']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/rides/{uuid}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/rides/{uuid}/complete']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/driver/rides/{uuid}/cancel']").exists());
    }

    @Test
    void createsListsUpdatesFindsAndSoftDeletesRide() throws Exception {
        String token = registerAndLogin("ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);
        String platformUuid = createPlatform(token);

        String createResponse = mockMvc.perform(post("/api/v1/driver/rides")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ridePayload(vehicleUuid, platformUuid, "2026-07-10T12:00:00Z", null, "10.50", "45.00", "5.00", "0.00", "Airport ride")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", not(blankOrNullString())))
                .andExpect(jsonPath("$.vehicleUuid").value(vehicleUuid))
                .andExpect(jsonPath("$.platformUuid").value(platformUuid))
                .andExpect(jsonPath("$.status").value("STARTED"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.notes").value("Airport ride"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String rideUuid = createResponse.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/v1/driver/rides")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].uuid").value(rideUuid));

        mockMvc.perform(get("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(rideUuid))
                .andExpect(jsonPath("$.status").value("STARTED"));

        mockMvc.perform(put("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ridePayload(vehicleUuid, platformUuid, "2026-07-10T12:05:00Z", null, "12.00", "52.00", "3.00", "1.00", "Updated ride")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(rideUuid))
                .andExpect(jsonPath("$.status").value("STARTED"))
                .andExpect(jsonPath("$.notes").value("Updated ride"));

        mockMvc.perform(delete("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/v1/driver/rides")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void completesRide() throws Exception {
        String token = registerAndLogin("complete-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/complete", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeRidePayload("2026-07-10T12:30:00Z", "15.00", "60.00", "4.00", "2.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(rideUuid))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.finishedAt").value("2026-07-10T12:30:00Z"))
                .andExpect(jsonPath("$.grossAmount").value(60.00));
    }

    @Test
    void completedRideGeneratesFinanceIncomeTransaction() throws Exception {
        String token = registerAndLogin("ride-income-" + UUID.randomUUID() + "@example.com", "strong-password");
        String userUuid = currentUserUuid(token);
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/complete", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeRidePayload("2026-07-10T12:30:00Z", "15.00", "60.00", "4.00", "2.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        FinancialTransaction transaction = financialTransactionRepository
                .findBySourceReferenceTypeAndSourceReferenceUuid(
                        RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                        UUID.fromString(rideUuid))
                .orElseThrow();

        assertThat(transaction.getUserUuid()).isEqualTo(UUID.fromString(userUuid));
        assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("64.00"));
        assertThat(transaction.getType().name()).isEqualTo("INCOME");
        assertThat(transaction.getSource().name()).isEqualTo("DRIVER");
        assertThat(transaction.getSourceEventId()).isNotNull();
        FinancialCategory category = financialCategoryRepository.findByUuidAndUserUuid(
                transaction.getCategoryUuid(),
                UUID.fromString(userUuid)).orElseThrow();
        assertThat(category.getTechnicalCode()).isEqualTo(RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE);
    }

    @Test
    void manualDriverRideIncomeCategoryDoesNotBlockTechnicalCategoryProvisioning() throws Exception {
        String token = registerAndLogin("manual-same-name-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String userUuid = currentUserUuid(token);
        financialCategoryRepository.save(manualCategory(UUID.fromString(userUuid), "Driver Ride Income"));
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/complete", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeRidePayload("2026-07-10T12:30:00Z", "15.00", "60.00", "4.00", "2.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        assertThat(financialCategoryRepository.findByUserUuidAndTechnicalCode(
                UUID.fromString(userUuid),
                RideCompletedFinanceListener.DRIVER_RIDE_INCOME_CODE)).isPresent();
        assertThat(financialTransactionRepository.findBySourceReferenceTypeAndSourceReferenceUuid(
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                UUID.fromString(rideUuid))).isPresent();
    }

    @Test
    void cancelledRideDoesNotGenerateFinanceTransaction() throws Exception {
        String token = registerAndLogin("cancel-no-income-" + UUID.randomUUID() + "@example.com", "strong-password");
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/cancel", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        assertThat(financialTransactionRepository.findBySourceReferenceTypeAndSourceReferenceUuid(
                RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                UUID.fromString(rideUuid))).isEmpty();
    }

    @Test
    void cancelsRideAndPreservesOperationalValues() throws Exception {
        String token = registerAndLogin("cancel-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/cancel", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(rideUuid))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.distanceKm").value(10.00))
                .andExpect(jsonPath("$.grossAmount").value(45.00))
                .andExpect(jsonPath("$.tipsAmount").value(2.00))
                .andExpect(jsonPath("$.tollAmount").value(0));
    }

    @Test
    void updatesStartedRide() throws Exception {
        String token = registerAndLogin("update-started-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);
        String platformUuid = createPlatform(token);
        String rideUuid = createRide(token, vehicleUuid, platformUuid);

        mockMvc.perform(put("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ridePayload(vehicleUuid, platformUuid, "2026-07-10T12:05:00Z", null, "12.00", "52.00", "3.00", "1.00", "Started ride updated")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(rideUuid))
                .andExpect(jsonPath("$.status").value("STARTED"))
                .andExpect(jsonPath("$.notes").value("Started ride updated"));
    }

    @Test
    void doesNotUpdateCompletedRide() throws Exception {
        String token = registerAndLogin("update-completed-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);
        String platformUuid = createPlatform(token);
        String rideUuid = createRide(token, vehicleUuid, platformUuid);

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/complete", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeRidePayload("2026-07-10T12:30:00Z", "15.00", "60.00", "4.00", "2.00")))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ridePayload(vehicleUuid, platformUuid, "2026-07-10T12:05:00Z", null, "12.00", "52.00", "3.00", "1.00", "Invalid update")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DRIVER_006"));
    }

    @Test
    void doesNotUpdateCancelledRide() throws Exception {
        String token = registerAndLogin("update-cancelled-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String vehicleUuid = createVehicle(token);
        String platformUuid = createPlatform(token);
        String rideUuid = createRide(token, vehicleUuid, platformUuid);

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/cancel", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ridePayload(vehicleUuid, platformUuid, "2026-07-10T12:05:00Z", null, "12.00", "52.00", "3.00", "1.00", "Invalid update")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DRIVER_006"));
    }

    @Test
    void rejectsInvalidRideStatusTransition() throws Exception {
        String token = registerAndLogin("invalid-ride-" + UUID.randomUUID() + "@example.com", "strong-password");
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/cancel", rideUuid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/complete", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeRidePayload("2026-07-10T12:30:00Z", "15.00", "60.00", "4.00", "2.00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DRIVER_006"));
    }

    @Test
    void isolatesRidesByAuthenticatedUser() throws Exception {
        String ownerToken = registerAndLogin("ride-owner-" + UUID.randomUUID() + "@example.com", "strong-password");
        String otherToken = registerAndLogin("ride-other-" + UUID.randomUUID() + "@example.com", "strong-password");
        String rideUuid = createRide(ownerToken, createVehicle(ownerToken), createPlatform(ownerToken));

        mockMvc.perform(get("/api/v1/driver/rides/{uuid}", rideUuid)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DRIVER_005"));

        mockMvc.perform(get("/api/v1/driver/rides")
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

    private String currentUserUuid(String token) throws Exception {
        String response = mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String createVehicle(String token) throws Exception {
        String response = mockMvc.perform(post("/api/v1/driver/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "Work Car",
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

    private String createPlatform(String token) throws Exception {
        String response = mockMvc.perform(post("/api/v1/driver/platforms")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Platform %s"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String createRide(String token, String vehicleUuid, String platformUuid) throws Exception {
        String response = mockMvc.perform(post("/api/v1/driver/rides")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ridePayload(vehicleUuid, platformUuid, "2026-07-10T12:00:00Z", null, "10.00", "45.00", "2.00", "0.00", "Ride")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private FinancialCategory manualCategory(UUID userUuid, String name) {
        Instant now = Instant.now();
        FinancialCategory category = new FinancialCategory();
        category.setUuid(UUID.randomUUID());
        category.setUserUuid(userUuid);
        category.setName(name);
        category.setType(CategoryType.INCOME);
        category.setDescription("Manual category");
        category.setIcon("category");
        category.setColor("#3366FF");
        category.setActive(true);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        return category;
    }

    private String ridePayload(
            String vehicleUuid,
            String platformUuid,
            String startedAt,
            String finishedAt,
            String distanceKm,
            String grossAmount,
            String tipsAmount,
            String tollAmount,
            String notes) {
        String finishedAtLine = finishedAt == null ? "" : "\"finishedAt\": \"%s\",".formatted(finishedAt);
        return """
                {
                  "vehicleUuid": "%s",
                  "platformUuid": "%s",
                  "startedAt": "%s",
                  %s
                  "distanceKm": %s,
                  "grossAmount": %s,
                  "tipsAmount": %s,
                  "tollAmount": %s,
                  "notes": "%s"
                }
                """.formatted(
                vehicleUuid,
                platformUuid,
                startedAt,
                finishedAtLine,
                distanceKm,
                grossAmount,
                tipsAmount,
                tollAmount,
                notes);
    }

    private String completeRidePayload(
            String finishedAt,
            String distanceKm,
            String grossAmount,
            String tipsAmount,
            String tollAmount) {
        return """
                {
                  "finishedAt": "%s",
                  "distanceKm": %s,
                  "grossAmount": %s,
                  "tipsAmount": %s,
                  "tollAmount": %s
                }
                """.formatted(finishedAt, distanceKm, grossAmount, tipsAmount, tollAmount);
    }

    private String plate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase();
    }
}
