package com.jumio.rideshare.repository;

import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for Driver entities.
 */
@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    /** Find a driver by their email address */
    Optional<Driver> findByEmail(String email);

    /** Check if an email is already registered */
    boolean existsByEmail(String email);

    /**
     * Find all currently available drivers.
     * Used as the candidate pool for ride matching.
     */
    List<Driver> findByAvailableTrue();

    /**
     * Find all available drivers with a specific vehicle type preference.
     * Falls back to all available drivers if none match the preference.
     */
    @Query("SELECT d FROM Driver d JOIN d.vehicle v " +
           "WHERE d.available = true AND v.vehicleType = :vehicleType")
    List<Driver> findAvailableDriversByVehicleType(@Param("vehicleType") VehicleType vehicleType);
}
