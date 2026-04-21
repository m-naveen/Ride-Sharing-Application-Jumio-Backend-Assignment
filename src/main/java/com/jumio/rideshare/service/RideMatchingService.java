package com.jumio.rideshare.service;

import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.enums.VehicleType;
import com.jumio.rideshare.exception.NoDriverAvailableException;
import com.jumio.rideshare.repository.DriverRepository;
import com.jumio.rideshare.util.DistanceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Service responsible for matching a ride request to the best available driver.
 *
 * Matching algorithm:
 *   1. Filter drivers by availability and (optionally) vehicle type.
 *   2. Fall back to all available drivers if no vehicle-type match is found.
 *   3. Sort by composite score: proximity (primary) and rating (secondary).
 *   4. Return the top-ranked driver.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RideMatchingService {

    private final DriverRepository driverRepository;

    /**
     * Finds the best available driver for a ride request.
     *
     * @param pickupLatitude  pickup latitude
     * @param pickupLongitude pickup longitude
     * @param vehicleType     preferred vehicle type (nullable — falls back to any)
     * @return the best matched Driver
     * @throws NoDriverAvailableException if no drivers are available
     */
    public Driver findBestDriver(double pickupLatitude, double pickupLongitude, VehicleType vehicleType) {

        List<Driver> candidates;

        // Try preferred vehicle type first
        if (vehicleType != null) {
            candidates = driverRepository.findAvailableDriversByVehicleType(vehicleType);
            log.info("Found {} drivers with vehicle type {}", candidates.size(), vehicleType);
        } else {
            candidates = driverRepository.findByAvailableTrue();
            log.info("Found {} available drivers (no vehicle type filter)", candidates.size());
        }

        // Fallback: if no match with vehicle type, try all available drivers
        if (candidates.isEmpty() && vehicleType != null) {
            log.info("No drivers with type {}; falling back to all available drivers", vehicleType);
            candidates = driverRepository.findByAvailableTrue();
        }

        if (candidates.isEmpty()) {
            throw new NoDriverAvailableException(
                    "No drivers are currently available. Please try again shortly.");
        }

        // Score each driver: lower distance is better, higher rating is better
        return candidates.stream()
                .min(Comparator.comparingDouble(driver ->
                        scoreDriver(driver, pickupLatitude, pickupLongitude)))
                .orElseThrow(() -> new NoDriverAvailableException("Unable to match a driver at this time."));
    }

    /**
     * Computes a composite matching score for a driver.
     * Lower score = better match.
     *
     * Score = distance (km) - (rating × 0.5)
     * The rating bonus (max 2.5 km equivalent) rewards higher-rated drivers
     * without overwhelming proximity.
     *
     * @param driver          candidate driver
     * @param pickupLatitude  pickup latitude
     * @param pickupLongitude pickup longitude
     * @return composite score (lower is better)
     */
    private double scoreDriver(Driver driver, double pickupLatitude, double pickupLongitude) {
        double distance = DistanceUtils.calculateDistance(
                driver.getCurrentLatitude(), driver.getCurrentLongitude(),
                pickupLatitude, pickupLongitude
        );
        double ratingBonus = driver.getRating() * 0.5;
        return distance - ratingBonus;
    }
}
