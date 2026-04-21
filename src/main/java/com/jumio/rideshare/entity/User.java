package com.jumio.rideshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Represents a rider (passenger) in the ride-sharing system.
 * Riders can request rides and make payments.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Full name of the rider */
    @NotBlank
    @Column(nullable = false)
    private String name;

    /** Unique email address used for identification */
    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    /** Phone number for contact */
    @Column(nullable = false)
    private String phone;

    /**
     * Payment method stored for processing ride payments.
     * In a real system this would be a token/reference to a payment vault.
     */
    @Column(name = "payment_info")
    private String paymentInfo;

    /** Wallet balance credited or maintained for this user */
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
}
