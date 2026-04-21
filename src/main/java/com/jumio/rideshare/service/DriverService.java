package com.jumio.rideshare.service;

import com.jumio.rideshare.dto.DriverRegistrationRequest;
import com.jumio.rideshare.dto.UpdateProfileRequest;
import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.entity.Vehicle;
import com.jumio.rideshare.exception.ResourceNotFoundException;
import com.jumio.rideshare.exception.RideBusinessException;
import com.jumio.rideshare.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for driver registration, profile management, and location updates.
 */
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;

    /**
     * Registers a new driver along with their vehicle.
     *
     * @param request registration details including vehicle info
     * @return persisted Driver entity
     * @throws RideBusinessException if the email is already registered
     */
    @Transactional
    public Driver registerDriver(DriverRegistrationRequest request) {
        if (driverRepository.existsByEmail(request.getEmail())) {
            throw new RideBusinessException("Email already registered: " + request.getEmail());
        }

        Vehicle vehicle = Vehicle.builder()
                .vehicleType(request.getVehicleType())
                .licensePlate(request.getLicensePlate())
                .capacity(request.getCapacity())
                .makeModel(request.getMakeModel())
                .build();

        Driver driver = Driver.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .vehicle(vehicle)
                .currentLatitude(request.getLatitude())
                .currentLongitude(request.getLongitude())
                .available(true)
                .rating(5.0)
                .ratingCount(0)
                .walletBalance(0.0)
                .build();

        return driverRepository.save(driver);
    }

    /**
     * Retrieves a driver by ID.
     *
     * @throws ResourceNotFoundException if not found
     */
    public Driver getDriverById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
    }

    /**
     * Returns all registered drivers.
     */
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    /**
     * Returns all currently available drivers.
     */
    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByAvailableTrue();
    }

    /**
     * Updates mutable profile and vehicle fields for a driver.
     *
     * @param id      driver ID
     * @param request fields to update
     * @return updated Driver entity
     */
    @Transactional
    public Driver updateDriver(Long id, UpdateProfileRequest request) {
        Driver driver = getDriverById(id);

        if (request.getName() != null)  driver.setName(request.getName());
        if (request.getPhone() != null) driver.setPhone(request.getPhone());

        // Update vehicle details if provided
        if (driver.getVehicle() != null) {
            if (request.getMakeModel() != null) driver.getVehicle().setMakeModel(request.getMakeModel());
            if (request.getCapacity() != null)  driver.getVehicle().setCapacity(request.getCapacity());
        }

        return driverRepository.save(driver);
    }

    /**
     * Updates a driver's real-time location.
     *
     * @param id        driver ID
     * @param latitude  new latitude
     * @param longitude new longitude
     * @return updated Driver entity
     */
    @Transactional
    public Driver updateLocation(Long id, Double latitude, Double longitude) {
        Driver driver = getDriverById(id);
        driver.setCurrentLatitude(latitude);
        driver.setCurrentLongitude(longitude);
        return driverRepository.save(driver);
    }

    /**
     * Toggles the driver's availability status.
     *
     * @param id        driver ID
     * @param available true = available, false = busy
     */
    @Transactional
    public void setAvailability(Long id, boolean available) {
        Driver driver = getDriverById(id);
        driver.setAvailable(available);
        driverRepository.save(driver);
    }
}
