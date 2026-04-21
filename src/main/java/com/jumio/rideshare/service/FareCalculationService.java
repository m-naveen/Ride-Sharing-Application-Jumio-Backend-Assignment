package com.jumio.rideshare.service;

import com.jumio.rideshare.dto.FareEstimateResponse;
import com.jumio.rideshare.util.DistanceUtils;
import com.jumio.rideshare.util.PromoCodeUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

/**
 * Service responsible for calculating ride fares.
 *
 * Fare formula:
 *   fare = (baseFare + pricePerKm × distanceKm) × surgeFactor - discount
 *
 * Surge pricing applies during peak hours:
 *   Morning: 07:00 - 10:00
 *   Evening: 17:00 - 21:00
 */
@Service
public class FareCalculationService {

    @Value("${rideshare.fare.base-fare:20.0}")
    private double baseFare;

    @Value("${rideshare.fare.price-per-km:12.0}")
    private double pricePerKm;

    @Value("${rideshare.fare.surge-multiplier:1.5}")
    private double surgeMultiplier;

    @Value("${rideshare.fare.peak-hours-morning-start:7}")
    private int morningStart;

    @Value("${rideshare.fare.peak-hours-morning-end:10}")
    private int morningEnd;

    @Value("${rideshare.fare.peak-hours-evening-start:17}")
    private int eveningStart;

    @Value("${rideshare.fare.peak-hours-evening-end:21}")
    private int eveningEnd;

    /**
     * Calculates fare for a ride given coordinates and an optional promo code.
     *
     * @param pickupLat      pickup latitude
     * @param pickupLon      pickup longitude
     * @param destinationLat destination latitude
     * @param destinationLon destination longitude
     * @param promoCode      optional promo code
     * @return detailed fare breakdown
     */
    public FareEstimateResponse calculateFare(double pickupLat, double pickupLon,
                                               double destinationLat, double destinationLon,
                                               String promoCode) {
        // Step 1: Calculate distance using Haversine formula
        double distanceKm = DistanceUtils.calculateDistance(pickupLat, pickupLon, destinationLat, destinationLon);

        // Step 2: Apply surge pricing if within peak hours
        boolean isSurge = isPeakHour(LocalTime.now());
        double effectiveSurge = isSurge ? surgeMultiplier : 1.0;

        // Step 3: Base fare calculation
        double distanceCharge = pricePerKm * distanceKm;
        double rawFare = (baseFare + distanceCharge) * effectiveSurge;

        // Step 4: Apply promo code discount if valid
        double discount = PromoCodeUtils.getDiscount(promoCode);

        // Ensure fare doesn't go below a minimum of baseFare
        double totalFare = Math.max(baseFare, rawFare - discount);
        totalFare = Math.round(totalFare * 100.0) / 100.0;

        String message = isSurge
                ? String.format("Surge pricing applied (%.1fx) — peak hours", effectiveSurge)
                : "Standard pricing";
        if (discount > 0) {
            message += String.format(" | Promo '%s' applied: -₹%.0f", promoCode, discount);
        }

        return FareEstimateResponse.builder()
                .distanceKm(distanceKm)
                .baseFare(baseFare)
                .distanceCharge(Math.round(distanceCharge * 100.0) / 100.0)
                .surgeMultiplier(effectiveSurge)
                .surge(isSurge)
                .discountAmount(discount)
                .totalFare(totalFare)
                .message(message)
                .build();
    }

    /**
     * Checks whether the given time falls within a peak-hour window.
     *
     * @param time the time to check
     * @return true if it is a peak hour
     */
    public boolean isPeakHour(LocalTime time) {
        int hour = time.getHour();
        boolean isMorningPeak = (hour >= morningStart && hour < morningEnd);
        boolean isEveningPeak = (hour >= eveningStart && hour < eveningEnd);
        return isMorningPeak || isEveningPeak;
    }
}
