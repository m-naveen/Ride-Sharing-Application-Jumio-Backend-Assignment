package com.jumio.rideshare.repository;

import com.jumio.rideshare.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for Payment entities.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Find a payment by the associated ride ID */
    Optional<Payment> findByRideId(Long rideId);

    /** Check if a payment already exists for a ride */
    boolean existsByRideId(Long rideId);
}
