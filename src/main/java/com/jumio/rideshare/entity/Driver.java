package com.jumio.rideshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Represents a driver in the ride-sharing system.
 * Drivers have a vehicle, a location, availability status, and a rating.
 */
@Entity
@Table(name = "drivers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full name of the driver */
    @NotBlank
    @Column(nullable = false)
    private String name;

    /** Unique email address for the driver */
    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    /** Contact phone number */
    @Column(nullable = false)
    private String phone;

    /**
     * Vehicle associated with this driver.
     * CascadeType.ALL ensures vehicle is persisted/removed with the driver.
     */
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id")
    private Vehicle vehicle;

    /** Driver's current latitude (updated as they move) */
    @Column(name = "current_latitude")
    @Builder.Default
    private Double currentLatitude = 0.0;

    /** Driver's current longitude (updated as they move) */
    @Column(name = "current_longitude")
    @Builder.Default
    private Double currentLongitude = 0.0;

    /**
     * Whether the driver is currently available to accept rides.
     * Set to false when a ride is in progress.
     */
    @Column(name = "is_available")
    @Builder.Default
    private Boolean available = true;

    /**
     * Average rating of the driver (1.0 - 5.0).
     * Used as a secondary sorting criterion in matching.
     */
    @Column(nullable = false)
    @Builder.Default
    private Double rating = 5.0;

    /** Total number of ratings received (used to compute rolling average) */
    @Column(name = "rating_count")
    @Builder.Default
    private Integer ratingCount = 0;

    /** Wallet balance — credited after each completed ride */
    @Column(name = "wallet_balance")
    @Builder.Default
    private Double walletBalance = 0.0;

    /** Timestamp when the account was created */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Updates the driver's rolling average rating after a new rating is received.
     *
     * @param newRating the rating given (1-5)
     */
    public void addRating(double newRating) {
        this.rating = ((this.rating * this.ratingCount) + newRating) / (this.ratingCount + 1);
        this.ratingCount++;
    }
}
