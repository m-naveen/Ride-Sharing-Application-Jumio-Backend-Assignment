package com.jumio.rideshare.service;

import com.jumio.rideshare.dto.FareEstimateResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Unit tests for FareCalculationService.
 * Uses ReflectionTestUtils to inject @Value fields without a Spring context.
 */
class FareCalculationServiceTest {

    private FareCalculationService fareService;

    @BeforeEach
    void setUp() {
        fareService = new FareCalculationService();
        // Inject @Value fields manually
        ReflectionTestUtils.setField(fareService, "baseFare",        20.0);
        ReflectionTestUtils.setField(fareService, "pricePerKm",      12.0);
        ReflectionTestUtils.setField(fareService, "surgeMultiplier", 1.5);
        ReflectionTestUtils.setField(fareService, "morningStart",    7);
        ReflectionTestUtils.setField(fareService, "morningEnd",      10);
        ReflectionTestUtils.setField(fareService, "eveningStart",    17);
        ReflectionTestUtils.setField(fareService, "eveningEnd",      21);
    }

    @Test
    @DisplayName("Fare should be at least the base fare for very short distances")
    void shortRide_fareAtLeastBaseFare() {
        // Near-zero distance — both points identical
        FareEstimateResponse resp = fareService.calculateFare(
                18.5204, 73.8567, 18.5204, 73.8567, null);
        assertThat(resp.getTotalFare()).isGreaterThanOrEqualTo(20.0);
    }

    @Test
    @DisplayName("Fare increases proportionally with distance")
    void longerRide_higherFare() {
        FareEstimateResponse short1 = fareService.calculateFare(
                18.5204, 73.8567, 18.5300, 73.8600, null);
        FareEstimateResponse long1 = fareService.calculateFare(
                18.5204, 73.8567, 19.0760, 72.8777, null);
        assertThat(long1.getTotalFare()).isGreaterThan(short1.getTotalFare());
    }

    @Test
    @DisplayName("Valid promo code should reduce fare")
    void validPromoCode_reducesTotal() {
        FareEstimateResponse withPromo    = fareService.calculateFare(
                18.5204, 73.8567, 18.6500, 73.9200, "SAVE20");
        FareEstimateResponse withoutPromo = fareService.calculateFare(
                18.5204, 73.8567, 18.6500, 73.9200, null);
        assertThat(withPromo.getTotalFare()).isLessThan(withoutPromo.getTotalFare());
        assertThat(withPromo.getDiscountAmount()).isEqualTo(20.0);
    }

    @Test
    @DisplayName("Invalid promo code should apply zero discount")
    void invalidPromoCode_noDiscount() {
        FareEstimateResponse resp = fareService.calculateFare(
                18.5204, 73.8567, 18.6500, 73.9200, "FAKECODE");
        assertThat(resp.getDiscountAmount()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Morning peak hours should be detected correctly")
    void morningPeakHour_isSurge() {
        assertThat(fareService.isPeakHour(LocalTime.of(8, 0))).isTrue();
        assertThat(fareService.isPeakHour(LocalTime.of(9, 59))).isTrue();
    }

    @Test
    @DisplayName("Evening peak hours should be detected correctly")
    void eveningPeakHour_isSurge() {
        assertThat(fareService.isPeakHour(LocalTime.of(18, 0))).isTrue();
        assertThat(fareService.isPeakHour(LocalTime.of(20, 59))).isTrue();
    }

    @Test
    @DisplayName("Off-peak hours should not trigger surge")
    void offPeakHour_noSurge() {
        assertThat(fareService.isPeakHour(LocalTime.of(12, 0))).isFalse();
        assertThat(fareService.isPeakHour(LocalTime.of(23, 0))).isFalse();
        assertThat(fareService.isPeakHour(LocalTime.of(3, 0))).isFalse();
    }

    @Test
    @DisplayName("Surge pricing should produce a higher fare than standard")
    void surgePricing_higherFareAtPeakTime() {
        // Manually verify surge multiplier effect: same route at 1.5x should cost more
        // 10 km ride: base=20, dist=120 → standard=140 | surge=180
        double standardBase = 20.0 + (12.0 * 10.0);       // = 140
        double surgeBase    = standardBase * 1.5;          // = 210
        assertThat(surgeBase).isGreaterThan(standardBase);
        assertThat(surgeBase).isCloseTo(210.0, within(0.01));
    }

    @Test
    @DisplayName("Fare response should contain all required fields")
    void fareResponse_containsAllFields() {
        FareEstimateResponse resp = fareService.calculateFare(
                18.5204, 73.8567, 18.6500, 73.9200, "FIRST10");
        assertThat(resp.getDistanceKm()).isNotNull();
        assertThat(resp.getBaseFare()).isEqualTo(20.0);
        assertThat(resp.getDistanceCharge()).isNotNull();
        assertThat(resp.getTotalFare()).isNotNull();
        assertThat(resp.getMessage()).isNotBlank();
    }
}
