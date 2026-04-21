package com.jumio.rideshare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request body for processing a ride payment.
 */
@Data
public class PaymentRequest {

    @NotNull(message = "Ride ID is required")
    private Long rideId;

    @NotNull(message = "User ID is required")
    private Long userId;

    /** Payment method, e.g. "CARD", "WALLET", "UPI" */
    private String paymentMethod;
}
