package com.jumio.rideshare.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Real-time driver location response for ride tracking.
 */
@Data
@Builder
public class LocationResponse {

    private Long rideId;
    private Long driverId;
    private String driverName;
    private Double latitude;
    private Double longitude;
    private String rideStatus;
}
