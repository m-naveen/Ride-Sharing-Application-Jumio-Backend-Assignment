package com.jumio.rideshare.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class that manages promotional discount codes.
 *
 * In a production system, promo codes would be stored in a database
 * with expiry dates and usage limits. Here we use a static map for simplicity.
 */
public final class PromoCodeUtils {

    /**
     * Map of valid promo codes to their flat discount amounts (in INR).
     */
    private static final Map<String, Double> PROMO_CODES = new HashMap<>();

    static {
        PROMO_CODES.put("FIRST10", 10.0);   // ₹10 off first ride
        PROMO_CODES.put("SAVE20", 20.0);    // ₹20 off
        PROMO_CODES.put("JUMIO50", 50.0);   // ₹50 off — Jumio special
        PROMO_CODES.put("WELCOME", 15.0);   // ₹15 off welcome ride
    }

    // Prevent instantiation
    private PromoCodeUtils() {}

    /**
     * Checks whether a given promo code is valid.
     *
     * @param code the promo code string
     * @return true if the code is valid
     */
    public static boolean isValid(String code) {
        if (code == null || code.isBlank()) return false;
        return PROMO_CODES.containsKey(code.toUpperCase());
    }

    /**
     * Returns the discount amount for a valid promo code.
     *
     * @param code the promo code string
     * @return discount amount in INR; 0.0 if code is invalid
     */
    public static double getDiscount(String code) {
        if (!isValid(code)) return 0.0;
        return PROMO_CODES.getOrDefault(code.toUpperCase(), 0.0);
    }
}
