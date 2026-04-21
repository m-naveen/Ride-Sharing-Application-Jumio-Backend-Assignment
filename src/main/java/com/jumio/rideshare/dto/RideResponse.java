package com.jumio.rideshare.dto;

import com.jumio.rideshare.enums.RideStatus;
import com.jumio.rideshare.enums.VehicleType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response object returned to the client for ride-related API calls.
 */
@Data
@Builder
public class RideResponse {

    private Long rideId;
    private RideStatus status;

    // Rider info
    private Long riderId;
    private String riderName;

    // Driver info (null until matched)
    private Long driverId;
    private String driverName;
    private Double driverRating;
    private Double driverLatitude;
    private Double driverLongitude;
    private String vehicleMakeModel;
    private String licensePlate;
    private VehicleType vehicleType;

    // Ride location details
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String pickupAddress;
    private Double destinationLatitude;
    private Double destinationLongitude;
    private String destinationAddress;

    // Fare details
    private Double distanceKm;
    private Double fareAmount;
    private Boolean surge;
    private Double discountAmount;
    private String promoCode;

    // Timestamps
    private LocalDateTime requestedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
