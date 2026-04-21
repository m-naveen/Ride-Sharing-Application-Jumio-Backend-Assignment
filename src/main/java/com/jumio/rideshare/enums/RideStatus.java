package com.jumio.rideshare.enums;

/**
 * Represents all possible states a ride can be in during its lifecycle.
 */
public enum RideStatus {
    /** Rider has requested a ride; awaiting driver match */
    REQUESTED,

    /** A driver has been matched and accepted the ride */
    ACCEPTED,

    /** Driver has picked up the rider; ride is in progress */
    IN_PROGRESS,

    /** Ride has been completed successfully */
    COMPLETED,

    /** Ride was cancelled (by rider, driver, or system) */
    CANCELLED,

    /** Payment has been collected after ride completion */
    PAYMENT_COLLECTED
}
