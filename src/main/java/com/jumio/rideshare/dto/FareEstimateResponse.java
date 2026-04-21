package com.jumio.rideshare.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Fare estimate response returned before a ride is confirmed.
 */
@Data
@Builder
public class FareEstimateResponse {

    private Double distanceKm;
    private Double baseFare;
    private Double distanceCharge;
    private Double surgeMultiplier;
    private Boolean surge;
    private Double discountAmount;
    private Double totalFare;
    private String message;
}
