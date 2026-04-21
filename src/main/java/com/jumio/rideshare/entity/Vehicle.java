package com.jumio.rideshare.entity;

import com.jumio.rideshare.enums.VehicleType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Represents the vehicle associated with a driver.
 * Each driver has exactly one vehicle registered.
 */
@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Type of vehicle (SEDAN, SUV, etc.) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;

    /** License plate number — must be unique */
    @NotBlank
    @Column(name = "license_plate", nullable = false, unique = true)
    private String licensePlate;

    /** Passenger capacity of the vehicle */
    @Column(nullable = false)
    private Integer capacity;

    /** Make and model of the vehicle, e.g. "Honda City" */
    @Column(name = "make_model")
    private String makeModel;
}
