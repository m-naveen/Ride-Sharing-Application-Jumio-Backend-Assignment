package com.jumio.rideshare.controller;

import com.jumio.rideshare.dto.*;
import com.jumio.rideshare.entity.Ride;
import com.jumio.rideshare.service.FareCalculationService;
import com.jumio.rideshare.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for ride requests, status updates, tracking, and fare estimation.
 *
 * Base path: /api/rides
 */
@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {

    private final RideService            rideService;
    private final FareCalculationService fareService;

    /**
     * POST /api/rides/request
     * Rider requests a new ride. Automatically matches a driver and calculates fare.
     */
    @PostMapping("/request")
    public ResponseEntity<ApiResponse<RideResponse>> requestRide(
            @Valid @RequestBody RideRequest request) {
        Ride ride = rideService.requestRide(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ride requested and driver matched.", rideService.toResponse(ride)));
    }

    /**
     * GET /api/rides/{id}
     * Get full details of a ride by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RideResponse>> getRide(@PathVariable Long id) {
        Ride ride = rideService.getRideById(id);
        return ResponseEntity.ok(ApiResponse.success("Ride retrieved.", rideService.toResponse(ride)));
    }

    /**
     * GET /api/rides/user/{userId}
     * Get all rides for a specific rider.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<RideResponse>>> getRidesByUser(@PathVariable Long userId) {
        List<RideResponse> rides = rideService.getRidesByUser(userId)
                .stream().map(rideService::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.success("Rides retrieved.", rides));
    }

    /**
     * GET /api/rides/driver/{driverId}
     * Get all rides for a specific driver.
     */
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<ApiResponse<List<RideResponse>>> getRidesByDriver(@PathVariable Long driverId) {
        List<RideResponse> rides = rideService.getRidesByDriver(driverId)
                .stream().map(rideService::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.success("Rides retrieved.", rides));
    }

    /**
     * PATCH /api/rides/{id}/status
     * Driver updates the ride status (ACCEPTED → IN_PROGRESS → COMPLETED).
     * Optionally includes updated driver GPS coordinates for tracking.
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<RideResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody RideStatusUpdateRequest request) {
        Ride ride = rideService.updateRideStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Ride status updated.", rideService.toResponse(ride)));
    }

    /**
     * GET /api/rides/{id}/location
     * Rider polls this endpoint to see the driver's current real-time location.
     */
    @GetMapping("/{id}/location")
    public ResponseEntity<ApiResponse<LocationResponse>> getDriverLocation(@PathVariable Long id) {
        LocationResponse location = rideService.getDriverLocation(id);
        return ResponseEntity.ok(ApiResponse.success("Driver location retrieved.", location));
    }

    /**
     * GET /api/rides/fare/estimate
     * Get a fare estimate before requesting a ride.
     *
     * Query params: pickupLat, pickupLon, destLat, destLon, promoCode (optional)
     */
    @GetMapping("/fare/estimate")
    public ResponseEntity<ApiResponse<FareEstimateResponse>> estimateFare(
            @RequestParam Double pickupLat,
            @RequestParam Double pickupLon,
            @RequestParam Double destLat,
            @RequestParam Double destLon,
            @RequestParam(required = false) String promoCode) {
        FareEstimateResponse estimate = fareService.calculateFare(
                pickupLat, pickupLon, destLat, destLon, promoCode);
        return ResponseEntity.ok(ApiResponse.success("Fare estimated.", estimate));
    }
}
