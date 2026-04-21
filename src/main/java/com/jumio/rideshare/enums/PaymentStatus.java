package com.jumio.rideshare.enums;

/**
 * Represents the state of a payment transaction for a ride.
 */
public enum PaymentStatus {
    /** Payment has been initiated but not yet processed */
    PENDING,

    /** Payment was successfully processed */
    SUCCESS,

    /** Payment processing failed */
    FAILED,

    /** Payment was refunded */
    REFUNDED
}
