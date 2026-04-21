package com.jumio.rideshare.entity;

import com.jumio.rideshare.enums.RideStatus;
import com.jumio.rideshare.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Core entity representing a ride in the system.
 * Tracks the full lifecycle from request to payment.
 */
@Entity
@Table(name = "rides")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The rider who requested this ride.
     * Lazy fetch to avoid unnecessary joins on list queries.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User rider;

    /**
     * The assigned driver. Null until a match is found.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;

    /** Latitude of the pickup point */
    @Column(name = "pickup_latitude", nullable = false)
    private Double pickupLatitude;

    /** Longitude of the pickup point */
    @Column(name = "pickup_longitude", nullable = false)
    private Double pickupLongitude;

    /** Human-readable pickup address (optional) */
    @Column(name = "pickup_address")
    private String pickupAddress;

    /** Latitude of the destination */
    @Column(name = "destination_latitude", nullable = false)
    private Double destinationLatitude;

    /** Longitude of the destination */
    @Column(name = "destination_longitude", nullable = false)
    private Double destinationLongitude;

    /** Human-readable destination address (optional) */
    @Column(name = "destination_address")
    private String destinationAddress;

    /** Preferred vehicle type requested by the rider */
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type_preference")
    private VehicleType vehicleTypePreference;

    /** Calculated distance of the ride in kilometers */
    @Column(name = "distance_km")
    private Double distanceKm;

    /** Calculated fare for this ride */
    @Column(name = "fare_amount")
    private Double fareAmount;

    /** Whether surge pricing was applied */
    @Column(name = "is_surge")
    @Builder.Default
    private Boolean surge = false;

    /** Promo code applied, if any */
    @Column(name = "promo_code")
    private String promoCode;

    /** Discount amount applied to this ride */
    @Column(name = "discount_amount")
    @Builder.Default
    private Double discountAmount = 0.0;

    /** Current status of the ride */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RideStatus status = RideStatus.REQUESTED;

    /** Timestamp when the ride was requested */
    @Column(name = "requested_at", updatable = false)
    private LocalDateTime requestedAt;

    /** Timestamp when the driver accepted */
    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    /** Timestamp when the ride started (driver picked up rider) */
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    /** Timestamp when the ride completed */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        this.requestedAt = LocalDateTime.now();
    }
}
