package com.jumio.rideshare.service;

import com.jumio.rideshare.util.DistanceUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Unit tests for the Haversine distance calculation utility.
 */
class DistanceUtilsTest {

    @Test
    @DisplayName("Same point should return 0 km distance")
    void samePoint_returnsZero() {
        double distance = DistanceUtils.calculateDistance(18.5204, 73.8567, 18.5204, 73.8567);
        assertThat(distance).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Pune to Mumbai should be approximately 150 km")
    void puneToMumbai_returnsApproximateDistance() {
        // Pune: 18.5204, 73.8567  |  Mumbai: 19.0760, 72.8777
        double distance = DistanceUtils.calculateDistance(18.5204, 73.8567, 19.0760, 72.8777);
        // Real road distance ~150 km; straight-line Haversine ~120 km
        assertThat(distance).isCloseTo(120.0, within(10.0));
    }

    @Test
    @DisplayName("Short distance within Pune should be a few km")
    void shortPuneDistance_returnsSmallValue() {
        // Shivajinagar to Koregaon Park — ~2.5 km straight line
        double distance = DistanceUtils.calculateDistance(18.5308, 73.8475, 18.5362, 73.8938);
        assertThat(distance).isBetween(3.0, 6.0);
    }

    @Test
    @DisplayName("Distance should be symmetric (A→B == B→A)")
    void distanceIsSymmetric() {
        double d1 = DistanceUtils.calculateDistance(18.5204, 73.8567, 19.0760, 72.8777);
        double d2 = DistanceUtils.calculateDistance(19.0760, 72.8777, 18.5204, 73.8567);
        assertThat(d1).isEqualTo(d2);
    }

    @Test
    @DisplayName("Distance should always be non-negative")
    void distance_alwaysNonNegative() {
        double d = DistanceUtils.calculateDistance(-33.8688, 151.2093, 51.5074, -0.1278);
        assertThat(d).isGreaterThan(0);
    }
}
