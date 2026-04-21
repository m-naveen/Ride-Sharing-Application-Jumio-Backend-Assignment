package com.jumio.rideshare.controller;

import com.jumio.rideshare.dto.ApiResponse;
import com.jumio.rideshare.dto.DriverRegistrationRequest;
import com.jumio.rideshare.dto.UpdateProfileRequest;
import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for driver registration, profile management,
 * location updates, and availability toggling.
 *
 * Base path: /api/drivers
 */
@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    /**
     * POST /api/drivers/register
     * Register a new driver with vehicle details.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Driver>> registerDriver(
            @Valid @RequestBody DriverRegistrationRequest request) {
        Driver driver = driverService.registerDriver(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Driver registered successfully.", driver));
    }

    /**
     * GET /api/drivers/{id}
     * Retrieve a driver profile by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> getDriver(@PathVariable Long id) {
        Driver driver = driverService.getDriverById(id);
        return ResponseEntity.ok(ApiResponse.success("Driver retrieved.", driver));
    }

    /**
     * GET /api/drivers
     * List all registered drivers.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Driver>>> getAllDrivers() {
        List<Driver> drivers = driverService.getAllDrivers();
        return ResponseEntity.ok(ApiResponse.success("Drivers retrieved.", drivers));
    }

    /**
     * GET /api/drivers/available
     * List all currently available drivers.
     */
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Driver>>> getAvailableDrivers() {
        List<Driver> drivers = driverService.getAvailableDrivers();
        return ResponseEntity.ok(ApiResponse.success("Available drivers retrieved.", drivers));
    }

    /**
     * PUT /api/drivers/{id}
     * Update a driver's profile or vehicle info.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> updateDriver(
            @PathVariable Long id,
            @RequestBody UpdateProfileRequest request) {
        Driver updated = driverService.updateDriver(id, request);
        return ResponseEntity.ok(ApiResponse.success("Driver profile updated.", updated));
    }

    /**
     * PATCH /api/drivers/{id}/location
     * Update the driver's real-time GPS coordinates.
     *
     * Query params: lat, lng
     */
    @PatchMapping("/{id}/location")
    public ResponseEntity<ApiResponse<Driver>> updateLocation(
            @PathVariable Long id,
            @RequestParam Double lat,
            @RequestParam Double lng) {
        Driver updated = driverService.updateLocation(id, lat, lng);
        return ResponseEntity.ok(ApiResponse.success("Driver location updated.", updated));
    }

    /**
     * PATCH /api/drivers/{id}/availability
     * Toggle driver availability (true = available, false = busy).
     *
     * Query param: available
     */
    @PatchMapping("/{id}/availability")
    public ResponseEntity<ApiResponse<Void>> setAvailability(
            @PathVariable Long id,
            @RequestParam boolean available) {
        driverService.setAvailability(id, available);
        String msg = available ? "Driver is now available." : "Driver is now unavailable.";
        return ResponseEntity.ok(ApiResponse.success(msg, null));
    }
}
