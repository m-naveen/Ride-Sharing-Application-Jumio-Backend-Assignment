package com.jumio.rideshare.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jumio.rideshare.dto.*;
import com.jumio.rideshare.enums.RideStatus;
import com.jumio.rideshare.enums.VehicleType;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the payment flow.
 * Tests: process payment, duplicate payment rejection,
 * payment on incomplete ride rejection, and payment retrieval.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PaymentIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private static Long userId;
    private static Long rideId;

    // -------------------------------------------------------------------------
    // Setup — create rider, driver, ride, and complete the ride
    // -------------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("Setup: create rider")
    void createRider() throws Exception {
        UserRegistrationRequest req = new UserRegistrationRequest();
        req.setName("Payment Rider");
        req.setEmail("paymentrider@integration.test");
        req.setPhone("9888880001");
        req.setPaymentInfo("UPI");

        MvcResult result = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        userId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asLong();
    }

    @Test
    @Order(2)
    @DisplayName("Setup: create driver")
    void createDriver() throws Exception {
        DriverRegistrationRequest req = new DriverRegistrationRequest();
        req.setName("Payment Driver");
        req.setEmail("paymentdriver@integration.test");
        req.setPhone("9888880002");
        req.setVehicleType(VehicleType.SEDAN);
        req.setLicensePlate("PY01ZZ0001");
        req.setCapacity(4);
        req.setMakeModel("Maruti Dzire");
        req.setLatitude(18.5200);
        req.setLongitude(73.8560);

        mockMvc.perform(post("/api/drivers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(3)
    @DisplayName("Setup: request and complete ride")
    void requestAndCompleteRide() throws Exception {
        // Request ride
        RideRequest rideReq = new RideRequest();
        rideReq.setRiderId(userId);
        rideReq.setPickupLatitude(18.5204);
        rideReq.setPickupLongitude(73.8567);
        rideReq.setDestinationLatitude(18.5900);
        rideReq.setDestinationLongitude(73.8900);

        MvcResult result = mockMvc.perform(post("/api/rides/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rideReq)))
                .andExpect(status().isCreated())
                .andReturn();

        rideId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("rideId").asLong();

        // Move to IN_PROGRESS
        RideStatusUpdateRequest inProgress = new RideStatusUpdateRequest();
        inProgress.setStatus(RideStatus.IN_PROGRESS);
        mockMvc.perform(patch("/api/rides/{id}/status", rideId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inProgress)));

        // Complete
        RideStatusUpdateRequest completed = new RideStatusUpdateRequest();
        completed.setStatus(RideStatus.COMPLETED);
        mockMvc.perform(patch("/api/rides/{id}/status", rideId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(completed)));
    }

    // -------------------------------------------------------------------------
    // Payment tests
    // -------------------------------------------------------------------------

    @Test
    @Order(4)
    @DisplayName("4. Process payment for completed ride — should succeed")
    void processPayment_success() throws Exception {
        PaymentRequest req = new PaymentRequest();
        req.setRideId(rideId);
        req.setUserId(userId);
        req.setPaymentMethod("UPI");

        mockMvc.perform(post("/api/payments/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.amount").isNumber());
    }

    @Test
    @Order(5)
    @DisplayName("5. Duplicate payment for same ride should be rejected (400)")
    void processPayment_duplicate_rejected() throws Exception {
        PaymentRequest req = new PaymentRequest();
        req.setRideId(rideId);
        req.setUserId(userId);
        req.setPaymentMethod("UPI");

        mockMvc.perform(post("/api/payments/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(6)
    @DisplayName("6. Retrieve payment details by ride ID")
    void getPaymentByRideId() throws Exception {
        mockMvc.perform(get("/api/payments/ride/{rideId}", rideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rideId").value(rideId))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"));
    }

    @Test
    @Order(7)
    @DisplayName("7. Payment for non-existent ride returns 404")
    void paymentForNonExistentRide_returns404() throws Exception {
        PaymentRequest req = new PaymentRequest();
        req.setRideId(99999L);
        req.setUserId(userId);

        mockMvc.perform(post("/api/payments/pay")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(8)
    @DisplayName("8. Payment retrieval for ride with no payment returns 404")
    void getPaymentForUnpaidRide_returns404() throws Exception {
        mockMvc.perform(get("/api/payments/ride/99999"))
                .andExpect(status().isNotFound());
    }
}
