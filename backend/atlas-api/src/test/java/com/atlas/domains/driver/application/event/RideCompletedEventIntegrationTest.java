package com.atlas.domains.driver.application.event;

import com.atlas.domains.finance.application.listener.RideCompletedFinanceListener;
import com.atlas.domains.finance.domain.entity.FinancialTransaction;
import com.atlas.domains.finance.domain.model.TransactionSource;
import com.atlas.domains.finance.domain.model.TransactionType;
import com.atlas.domains.finance.domain.repository.FinancialTransactionRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class RideCompletedEventIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinancialTransactionRepository financialTransactionRepository;

    @Test
    void completingRidePublishesEventAndCreatesIncomeTransaction() throws Exception {
        String token = registerAndLogin("ride-event-" + UUID.randomUUID() + "@example.com", "strong-password");
        String rideUuid = createRide(token, createVehicle(token), createPlatform(token));

        mockMvc.perform(post("/api/v1/driver/rides/{uuid}/complete", rideUuid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "finishedAt": "2026-07-10T12:30:00Z",
                                  "distanceKm": 15.00,
                                  "grossAmount": 60.00,
                                  "tipsAmount": 4.00,
                                  "tollAmount": 2.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        FinancialTransaction transaction = financialTransactionRepository
                .findBySourceReferenceTypeAndSourceReferenceUuid(
                        RideCompletedFinanceListener.RIDE_REFERENCE_TYPE,
                        UUID.fromString(rideUuid))
                .orElseThrow();

        assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("64.00"));
        assertThat(transaction.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(transaction.getSource()).isEqualTo(TransactionSource.DRIVER);
        assertThat(transaction.getSourceReferenceUuid()).isEqualTo(UUID.fromString(rideUuid));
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
                        .content("""
                                {
                                  "vehicleUuid": "%s",
                                  "platformUuid": "%s",
                                  "startedAt": "2026-07-10T12:00:00Z",
                                  "distanceKm": 10.00,
                                  "grossAmount": 45.00,
                                  "tipsAmount": 2.00,
                                  "tollAmount": 0.00,
                                  "notes": "Ride"
                                }
                                """.formatted(vehicleUuid, platformUuid)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return response.replaceAll(".*\\\"uuid\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String plate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase();
    }
}
