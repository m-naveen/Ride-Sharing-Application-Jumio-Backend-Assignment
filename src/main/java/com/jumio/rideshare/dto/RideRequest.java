package com.jumio.rideshare.dto;

import com.jumio.rideshare.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request body for a rider requesting a new ride.
 */
@Data
public class RideRequest {

    @NotNull(message = "Rider ID is required")
    private Long riderId;

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLongitude;

    /** Optional human-readable pickup address */
    private String pickupAddress;

    @NotNull(message = "Destination latitude is required")
    private Double destinationLatitude;

    @NotNull(message = "Destination longitude is required")
    private Double destinationLongitude;

    /** Optional human-readable destination address */
    private String destinationAddress;

    /** Optional vehicle type preference; if null, any type is matched */
    private VehicleType vehicleTypePreference;

    /** Optional promo code for discounts */
    private String promoCode;
}
