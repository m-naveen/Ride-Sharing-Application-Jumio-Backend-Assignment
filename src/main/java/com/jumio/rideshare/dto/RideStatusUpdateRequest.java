package com.jumio.rideshare.dto;

import com.jumio.rideshare.enums.RideStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request body for a driver updating the status of a ride.
 */
@Data
public class RideStatusUpdateRequest {

    @NotNull(message = "New status is required")
    private RideStatus status;

    /** Updated driver latitude (for real-time tracking) */
    private Double driverLatitude;

    /** Updated driver longitude (for real-time tracking) */
    private Double driverLongitude;
}
