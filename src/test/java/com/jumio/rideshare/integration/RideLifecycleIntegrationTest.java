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
 * Integration tests for the full ride lifecycle:
 *   Register rider → Register driver → Request ride → Update status → Complete ride.
 *
 * Uses @SpringBootTest with full application context and H2 in-memory DB.
 * @DirtiesContext ensures a clean DB state for each test class.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RideLifecycleIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    // Shared state across ordered tests
    private static Long userId;
    private static Long driverId;
    private static Long rideId;

    // -------------------------------------------------------------------------
    // 1. Register a rider
    // -------------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("1. Register a new rider")
    void registerRider() throws Exception {
        UserRegistrationRequest req = new UserRegistrationRequest();
        req.setName("Test Rider");
        req.setEmail("rider@integration.test");
        req.setPhone("9999990001");
        req.setPaymentInfo("WALLET");

        MvcResult result = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("rider@integration.test"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        userId = objectMapper.readTree(body).path("data").path("id").asLong();
        assertThat(userId).isPositive();
    }

    // -------------------------------------------------------------------------
    // 2. Register a driver
    // -------------------------------------------------------------------------
    @Test
    @Order(2)
    @DisplayName("2. Register a new driver with vehicle")
    void registerDriver() throws Exception {
        DriverRegistrationRequest req = new DriverRegistrationRequest();
        req.setName("Test Driver");
        req.setEmail("driver@integration.test");
        req.setPhone("9999990002");
        req.setVehicleType(VehicleType.SEDAN);
        req.setLicensePlate("TS09ZZ9999");
        req.setCapacity(4);
        req.setMakeModel("Hyundai Verna");
        req.setLatitude(18.5204);
        req.setLongitude(73.8567);

        MvcResult result = mockMvc.perform(post("/api/drivers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.vehicle.vehicleType").value("SEDAN"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        driverId = objectMapper.readTree(body).path("data").path("id").asLong();
        assertThat(driverId).isPositive();
    }

    // -------------------------------------------------------------------------
    // 3. Request a ride
    // -------------------------------------------------------------------------
    @Test
    @Order(3)
    @DisplayName("3. Rider requests a ride — driver should be auto-matched")
    void requestRide() throws Exception {
        RideRequest req = new RideRequest();
        req.setRiderId(userId);
        req.setPickupLatitude(18.5204);
        req.setPickupLongitude(73.8567);
        req.setPickupAddress("Shivajinagar, Pune");
        req.setDestinationLatitude(18.6500);
        req.setDestinationLongitude(73.9200);
        req.setDestinationAddress("Wagholi, Pune");
        req.setVehicleTypePreference(VehicleType.SEDAN);

        MvcResult result = mockMvc.perform(post("/api/rides/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.data.driverId").isNotEmpty())
                .andExpect(jsonPath("$.data.fareAmount").isNumber())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        rideId = objectMapper.readTree(body).path("data").path("rideId").asLong();
        assertThat(rideId).isPositive();
    }

    // -------------------------------------------------------------------------
    // 4. Get ride details
    // -------------------------------------------------------------------------
    @Test
    @Order(4)
    @DisplayName("4. Retrieve ride details by ID")
    void getRideById() throws Exception {
        mockMvc.perform(get("/api/rides/{id}", rideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rideId").value(rideId))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));
    }

    // -------------------------------------------------------------------------
    // 5. Check driver location (tracking)
    // -------------------------------------------------------------------------
    @Test
    @Order(5)
    @DisplayName("5. Rider can view driver's current location")
    void getDriverLocation() throws Exception {
        mockMvc.perform(get("/api/rides/{id}/location", rideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rideId").value(rideId))
                .andExpect(jsonPath("$.data.latitude").isNumber())
                .andExpect(jsonPath("$.data.longitude").isNumber());
    }

    // -------------------------------------------------------------------------
    // 6. Driver marks ride IN_PROGRESS
    // -------------------------------------------------------------------------
    @Test
    @Order(6)
    @DisplayName("6. Driver starts the ride (ACCEPTED → IN_PROGRESS)")
    void startRide() throws Exception {
        RideStatusUpdateRequest req = new RideStatusUpdateRequest();
        req.setStatus(RideStatus.IN_PROGRESS);
        req.setDriverLatitude(18.5210);
        req.setDriverLongitude(73.8570);

        mockMvc.perform(patch("/api/rides/{id}/status", rideId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }

    // -------------------------------------------------------------------------
    // 7. Driver completes ride
    // -------------------------------------------------------------------------
    @Test
    @Order(7)
    @DisplayName("7. Driver completes the ride (IN_PROGRESS → COMPLETED)")
    void completeRide() throws Exception {
        RideStatusUpdateRequest req = new RideStatusUpdateRequest();
        req.setStatus(RideStatus.COMPLETED);

        mockMvc.perform(patch("/api/rides/{id}/status", rideId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.completedAt").isNotEmpty());
    }

    // -------------------------------------------------------------------------
    // 8. Get fare estimate
    // -------------------------------------------------------------------------
    @Test
    @Order(8)
    @DisplayName("8. Fare estimate endpoint returns valid fare breakdown")
    void fareEstimate() throws Exception {
        mockMvc.perform(get("/api/rides/fare/estimate")
                        .param("pickupLat",  "18.5204")
                        .param("pickupLon",  "73.8567")
                        .param("destLat",    "18.6500")
                        .param("destLon",    "73.9200")
                        .param("promoCode",  "SAVE20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalFare").isNumber())
                .andExpect(jsonPath("$.data.distanceKm").isNumber())
                .andExpect(jsonPath("$.data.discountAmount").value(20.0));
    }

    // -------------------------------------------------------------------------
    // 9. Reject invalid status transition
    // -------------------------------------------------------------------------
    @Test
    @Order(9)
    @DisplayName("9. Invalid status transition should return 400")
    void invalidStatusTransition_returns400() throws Exception {
        // Ride is now COMPLETED — cannot go back to IN_PROGRESS
        RideStatusUpdateRequest req = new RideStatusUpdateRequest();
        req.setStatus(RideStatus.IN_PROGRESS);

        mockMvc.perform(patch("/api/rides/{id}/status", rideId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
