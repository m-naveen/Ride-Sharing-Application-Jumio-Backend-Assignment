package com.jumio.rideshare.util;

/**
 * Utility class for geographical distance calculations.
 *
 * Uses the Haversine formula to compute the great-circle distance
 * between two points on the Earth given their latitude/longitude.
 */
public final class DistanceUtils {

    /** Earth's mean radius in kilometres */
    private static final double EARTH_RADIUS_KM = 6371.0;

    // Prevent instantiation
    private DistanceUtils() {}

    /**
     * Calculates the straight-line distance between two geographic coordinates
     * using the Haversine formula.
     *
     * @param lat1 latitude of point 1 in decimal degrees
     * @param lon1 longitude of point 1 in decimal degrees
     * @param lat2 latitude of point 2 in decimal degrees
     * @param lon2 longitude of point 2 in decimal degrees
     * @return distance in kilometres, rounded to 2 decimal places
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distanceKm = EARTH_RADIUS_KM * c;

        // Round to 2 decimal places
        return Math.round(distanceKm * 100.0) / 100.0;
    }
}
