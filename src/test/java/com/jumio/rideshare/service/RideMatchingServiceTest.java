package com.jumio.rideshare.service;

import com.jumio.rideshare.entity.Driver;
import com.jumio.rideshare.entity.Vehicle;
import com.jumio.rideshare.enums.VehicleType;
import com.jumio.rideshare.exception.NoDriverAvailableException;
import com.jumio.rideshare.repository.DriverRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RideMatchingService using Mockito.
 */
@ExtendWith(MockitoExtension.class)
class RideMatchingServiceTest {

    @Mock  private DriverRepository driverRepository;
    @InjectMocks private RideMatchingService matchingService;

    // Pickup point: Shivajinagar, Pune
    private static final double PICKUP_LAT = 18.5308;
    private static final double PICKUP_LON = 73.8475;

    private Driver nearDriver;
    private Driver farDriver;

    @BeforeEach
    void setUp() {
        // nearDriver is ~1 km from pickup, rating 4.5
        nearDriver = buildDriver(1L, 18.5300, 73.8480, 4.5, VehicleType.SEDAN, true);
        // farDriver is ~5 km from pickup, rating 4.9
        farDriver  = buildDriver(2L, 18.5700, 73.8800, 4.9, VehicleType.SEDAN, true);
    }

    @Test
    @DisplayName("Should match the nearest available driver")
    void findBestDriver_returnNearestDriver() {
        when(driverRepository.findAvailableDriversByVehicleType(VehicleType.SEDAN))
                .thenReturn(List.of(nearDriver, farDriver));

        Driver matched = matchingService.findBestDriver(PICKUP_LAT, PICKUP_LON, VehicleType.SEDAN);

        assertThat(matched.getId()).isEqualTo(nearDriver.getId());
    }

    @Test
    @DisplayName("Should throw NoDriverAvailableException when no drivers exist")
    void findBestDriver_noDrivers_throwsException() {
        when(driverRepository.findAvailableDriversByVehicleType(any()))
                .thenReturn(Collections.emptyList());
        when(driverRepository.findByAvailableTrue())
                .thenReturn(Collections.emptyList());

        assertThatThrownBy(() ->
                matchingService.findBestDriver(PICKUP_LAT, PICKUP_LON, VehicleType.SEDAN))
                .isInstanceOf(NoDriverAvailableException.class);
    }

    @Test
    @DisplayName("Should fall back to all available drivers when no vehicle type match")
    void findBestDriver_fallsBackWhenNoVehicleTypeMatch() {
        when(driverRepository.findAvailableDriversByVehicleType(VehicleType.SUV))
                .thenReturn(Collections.emptyList());
        when(driverRepository.findByAvailableTrue())
                .thenReturn(List.of(nearDriver));

        Driver matched = matchingService.findBestDriver(PICKUP_LAT, PICKUP_LON, VehicleType.SUV);

        assertThat(matched).isNotNull();
        verify(driverRepository).findByAvailableTrue();
    }

    @Test
    @DisplayName("Should find driver without vehicle type preference")
    void findBestDriver_noVehicleTypePref_returnsAnyDriver() {
        when(driverRepository.findByAvailableTrue())
                .thenReturn(List.of(nearDriver, farDriver));

        Driver matched = matchingService.findBestDriver(PICKUP_LAT, PICKUP_LON, null);

        assertThat(matched).isNotNull();
        verify(driverRepository).findByAvailableTrue();
        verify(driverRepository, never()).findAvailableDriversByVehicleType(any());
    }

    @Test
    @DisplayName("Single available driver should always be matched")
    void findBestDriver_singleDriver_alwaysMatched() {
        when(driverRepository.findByAvailableTrue()).thenReturn(List.of(nearDriver));

        Driver matched = matchingService.findBestDriver(PICKUP_LAT, PICKUP_LON, null);

        assertThat(matched.getId()).isEqualTo(nearDriver.getId());
    }

    // --- Helper ---

    private Driver buildDriver(Long id, double lat, double lon, double rating,
                                VehicleType type, boolean available) {
        Vehicle vehicle = Vehicle.builder()
                .id(id).vehicleType(type)
                .licensePlate("MH-" + id)
                .capacity(4).makeModel("Test Car")
                .build();
        return Driver.builder()
                .id(id).name("Driver " + id)
                .email("driver" + id + "@test.com").phone("900000000" + id)
                .vehicle(vehicle)
                .currentLatitude(lat).currentLongitude(lon)
                .available(available).rating(rating).ratingCount(10)
                .walletBalance(0.0)
                .build();
    }
}
