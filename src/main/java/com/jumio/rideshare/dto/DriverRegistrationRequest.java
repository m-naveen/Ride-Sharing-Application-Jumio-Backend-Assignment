package com.jumio.rideshare.dto;

import com.jumio.rideshare.enums.VehicleType;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Request body for registering a new driver along with their vehicle.
 */
@Data
public class DriverRegistrationRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phone;

    // --- Vehicle details ---

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotBlank(message = "License plate is required")
    private String licensePlate;

    @NotNull(message = "Vehicle capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    /** e.g. "Honda City", "Maruti Swift" */
    private String makeModel;

    /** Initial latitude of the driver */
    @NotNull(message = "Initial latitude is required")
    private Double latitude;

    /** Initial longitude of the driver */
    @NotNull(message = "Initial longitude is required")
    private Double longitude;
}
