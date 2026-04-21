package com.jumio.rideshare.service;

import com.jumio.rideshare.dto.*;
import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.entity.Ride;
import com.jumio.rideshare.entity.User;
import com.jumio.rideshare.enums.RideStatus;
import com.jumio.rideshare.exception.ResourceNotFoundException;
import com.jumio.rideshare.exception.RideBusinessException;
import com.jumio.rideshare.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Core service managing the full ride lifecycle:
 * request → match → accept → in-progress → complete → payment-collected.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RideService {

    private final RideRepository rideRepository;
    private final UserService userService;
    private final DriverService driverService;
    private final RideMatchingService matchingService;
    private final FareCalculationService fareService;

    /**
     * Creates a new ride request, matches a driver, and calculates the fare.
     *
     * @param request ride request details from the rider
     * @return the created Ride entity with driver matched and fare calculated
     */
    @Transactional
    public Ride requestRide(RideRequest request) {
        // Validate rider exists
        User rider = userService.getUserById(request.getRiderId());

        // Find best available driver
        Driver driver = matchingService.findBestDriver(
                request.getPickupLatitude(),
                request.getPickupLongitude(),
                request.getVehicleTypePreference()
        );

        // Calculate fare
        FareEstimateResponse fareEstimate = fareService.calculateFare(
                request.getPickupLatitude(), request.getPickupLongitude(),
                request.getDestinationLatitude(), request.getDestinationLongitude(),
                request.getPromoCode()
        );

        // Build and persist the ride
        Ride ride = Ride.builder()
                .rider(rider)
                .driver(driver)
                .pickupLatitude(request.getPickupLatitude())
                .pickupLongitude(request.getPickupLongitude())
                .pickupAddress(request.getPickupAddress())
                .destinationLatitude(request.getDestinationLatitude())
                .destinationLongitude(request.getDestinationLongitude())
                .destinationAddress(request.getDestinationAddress())
                .vehicleTypePreference(request.getVehicleTypePreference())
                .distanceKm(fareEstimate.getDistanceKm())
                .fareAmount(fareEstimate.getTotalFare())
                .surge(fareEstimate.getSurge())
                .promoCode(request.getPromoCode())
                .discountAmount(fareEstimate.getDiscountAmount())
                .status(RideStatus.ACCEPTED) // Auto-accept on match
                .acceptedAt(LocalDateTime.now())
                .build();

        // Mark driver as unavailable
        driverService.setAvailability(driver.getId(), false);

        Ride saved = rideRepository.save(ride);
        log.info("Ride {} created — rider={} driver={} fare={}",
                saved.getId(), rider.getId(), driver.getId(), saved.getFareAmount());
        return saved;
    }

    /**
     * Retrieves a ride by its ID.
     *
     * @throws ResourceNotFoundException if the ride does not exist
     */
    public Ride getRideById(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));
    }

    /**
     * Returns all rides for a given rider.
     */
    public List<Ride> getRidesByUser(Long userId) {
        userService.getUserById(userId); // validate user exists
        return rideRepository.findByRiderId(userId);
    }

    /**
     * Returns all rides assigned to a given driver.
     */
    public List<Ride> getRidesByDriver(Long driverId) {
        driverService.getDriverById(driverId); // validate driver exists
        return rideRepository.findByDriverId(driverId);
    }

    /**
     * Updates the status of a ride (called by the driver).
     * Enforces valid status transitions and handles side-effects
     * (e.g. marking driver available on completion).
     *
     * Valid transitions:
     *   ACCEPTED → IN_PROGRESS
     *   IN_PROGRESS → COMPLETED
     *   ACCEPTED | IN_PROGRESS → CANCELLED
     *
     * @param rideId  the ride to update
     * @param request new status and optional driver location
     * @return updated Ride entity
     */
    @Transactional
    public Ride updateRideStatus(Long rideId, RideStatusUpdateRequest request) {
        Ride ride = getRideById(rideId);
        RideStatus newStatus = request.getStatus();

        validateStatusTransition(ride.getStatus(), newStatus);

        // Update driver location if provided
        if (request.getDriverLatitude() != null && request.getDriverLongitude() != null
                && ride.getDriver() != null) {
            driverService.updateLocation(
                    ride.getDriver().getId(),
                    request.getDriverLatitude(),
                    request.getDriverLongitude()
            );
        }

        // Apply status-specific side effects
        switch (newStatus) {
            case IN_PROGRESS -> ride.setStartedAt(LocalDateTime.now());
            case COMPLETED -> {
                ride.setCompletedAt(LocalDateTime.now());
                // Driver is now free to accept new rides
                if (ride.getDriver() != null) {
                    driverService.setAvailability(ride.getDriver().getId(), true);
                }
            }
            case CANCELLED -> {
                // Free up driver on cancellation
                if (ride.getDriver() != null) {
                    driverService.setAvailability(ride.getDriver().getId(), true);
                }
            }
            default -> { /* PAYMENT_COLLECTED handled in PaymentService */ }
        }

        ride.setStatus(newStatus);
        Ride updated = rideRepository.save(ride);
        log.info("Ride {} status updated: {} → {}", rideId, ride.getStatus(), newStatus);
        return updated;
    }

    /**
     * Returns the real-time driver location for a ride.
     *
     * @param rideId the ride ID
     * @return location response with driver coordinates
     */
    public LocationResponse getDriverLocation(Long rideId) {
        Ride ride = getRideById(rideId);

        if (ride.getDriver() == null) {
            throw new RideBusinessException("No driver assigned to ride " + rideId);
        }

        Driver driver = ride.getDriver();
        return LocationResponse.builder()
                .rideId(rideId)
                .driverId(driver.getId())
                .driverName(driver.getName())
                .latitude(driver.getCurrentLatitude())
                .longitude(driver.getCurrentLongitude())
                .rideStatus(ride.getStatus().name())
                .build();
    }

    /**
     * Validates that a ride status transition is allowed.
     *
     * @param current the current status
     * @param next    the requested new status
     * @throws RideBusinessException if the transition is invalid
     */
    private void validateStatusTransition(RideStatus current, RideStatus next) {
        boolean valid = switch (current) {
            case REQUESTED          -> next == RideStatus.ACCEPTED || next == RideStatus.CANCELLED;
            case ACCEPTED           -> next == RideStatus.IN_PROGRESS || next == RideStatus.CANCELLED;
            case IN_PROGRESS        -> next == RideStatus.COMPLETED || next == RideStatus.CANCELLED;
            case COMPLETED          -> next == RideStatus.PAYMENT_COLLECTED;
            case CANCELLED,
                 PAYMENT_COLLECTED  -> false; // Terminal states
        };

        if (!valid) {
            throw new RideBusinessException(
                    String.format("Invalid status transition: %s → %s", current, next));
        }
    }

    /**
     * Converts a Ride entity to a RideResponse DTO.
     */
    public RideResponse toResponse(Ride ride) {
        Driver driver = ride.getDriver();
        RideResponse.RideResponseBuilder builder = RideResponse.builder()
                .rideId(ride.getId())
                .status(ride.getStatus())
                .riderId(ride.getRider().getId())
                .riderName(ride.getRider().getName())
                .pickupLatitude(ride.getPickupLatitude())
                .pickupLongitude(ride.getPickupLongitude())
                .pickupAddress(ride.getPickupAddress())
                .destinationLatitude(ride.getDestinationLatitude())
                .destinationLongitude(ride.getDestinationLongitude())
                .destinationAddress(ride.getDestinationAddress())
                .distanceKm(ride.getDistanceKm())
                .fareAmount(ride.getFareAmount())
                .surge(ride.getSurge())
                .discountAmount(ride.getDiscountAmount())
                .promoCode(ride.getPromoCode())
                .requestedAt(ride.getRequestedAt())
                .acceptedAt(ride.getAcceptedAt())
                .startedAt(ride.getStartedAt())
                .completedAt(ride.getCompletedAt());

        if (driver != null) {
            builder.driverId(driver.getId())
                   .driverName(driver.getName())
                   .driverRating(driver.getRating())
                   .driverLatitude(driver.getCurrentLatitude())
                   .driverLongitude(driver.getCurrentLongitude());

            if (driver.getVehicle() != null) {
                builder.vehicleMakeModel(driver.getVehicle().getMakeModel())
                       .licensePlate(driver.getVehicle().getLicensePlate())
                       .vehicleType(driver.getVehicle().getVehicleType());
            }
        }

        return builder.build();
    }
}
