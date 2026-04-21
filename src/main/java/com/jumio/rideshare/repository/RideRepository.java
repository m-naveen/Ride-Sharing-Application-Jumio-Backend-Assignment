package com.jumio.rideshare.repository;

import com.jumio.rideshare.entity.Ride;
import com.jumio.rideshare.enums.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for Ride entities.
 */
@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    /** Get all rides for a given rider */
    List<Ride> findByRiderId(Long riderId);

    /** Get all rides assigned to a specific driver */
    List<Ride> findByDriverId(Long driverId);

    /** Get all rides in a particular status */
    List<Ride> findByStatus(RideStatus status);

    /** Get all rides for a rider filtered by status */
    List<Ride> findByRiderIdAndStatus(Long riderId, RideStatus status);
}
