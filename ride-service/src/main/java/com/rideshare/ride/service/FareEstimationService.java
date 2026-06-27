package com.rideshare.ride.service;

import com.rideshare.common.dto.FareEstimateRequest;
import com.rideshare.common.dto.FareEstimateResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating ride fare estimates.
 * Uses distance-based pricing with surge multiplier and pool discounts.
 */
@Service
public class FareEstimationService {

    // Base fare constants
    private static final BigDecimal BASE_FARE = new BigDecimal("30.00");        // Base fare in currency
    private static final BigDecimal PER_KM_RATE = new BigDecimal("12.00");      // Rate per km
    private static final BigDecimal PER_MINUTE_RATE = new BigDecimal("2.00");   // Rate per minute
    private static final BigDecimal POOL_DISCOUNT = new BigDecimal("0.30");     // 30% discount for pool
    private static final BigDecimal MIN_FARE = new BigDecimal("50.00");         // Minimum fare

    // Earth radius in km for Haversine
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Estimate fare based on pickup/dropoff coordinates and ride type.
     */
    public FareEstimateResponse estimateFare(FareEstimateRequest request) {
        // Calculate distance using Haversine formula
        double distanceKm = calculateDistance(
                request.getPickupLat(), request.getPickupLng(),
                request.getDropoffLat(), request.getDropoffLng()
        );

        // Estimate duration (average speed ~25 km/h in city)
        int estimatedDurationMins = (int) Math.ceil((distanceKm / 25.0) * 60);

        // Calculate fare
        BigDecimal distance = BigDecimal.valueOf(distanceKm).setScale(2, RoundingMode.HALF_UP);
        BigDecimal distanceFare = PER_KM_RATE.multiply(distance);
        BigDecimal timeFare = PER_MINUTE_RATE.multiply(BigDecimal.valueOf(estimatedDurationMins));

        // Surge multiplier (can be dynamic based on demand — using 1.0 as default)
        BigDecimal surgeMultiplier = calculateSurgeMultiplier();

        BigDecimal totalFare = BASE_FARE
                .add(distanceFare)
                .add(timeFare)
                .multiply(surgeMultiplier)
                .setScale(2, RoundingMode.HALF_UP);

        // Apply pool discount
        BigDecimal poolDiscount = BigDecimal.ZERO;
        String rideType = request.getRideType() != null ? request.getRideType().toUpperCase() : "STANDARD";
        if ("POOL".equals(rideType)) {
            poolDiscount = totalFare.multiply(POOL_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            totalFare = totalFare.subtract(poolDiscount);
        }

        // Ensure minimum fare
        if (totalFare.compareTo(MIN_FARE) < 0) {
            totalFare = MIN_FARE;
        }

        return FareEstimateResponse.builder()
                .estimatedFare(totalFare)
                .distanceKm(distance)
                .estimatedDurationMins(estimatedDurationMins)
                .rideType(rideType)
                .baseFare(BASE_FARE)
                .perKmRate(PER_KM_RATE)
                .surgeMultiplier(surgeMultiplier)
                .poolDiscount(poolDiscount)
                .build();
    }

    /**
     * Calculate distance between two coordinates using the Haversine formula.
     */
    public double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Calculate surge multiplier based on demand.
     * In production, this would use real-time demand data.
     */
    private BigDecimal calculateSurgeMultiplier() {
        // Default: no surge. Can be extended with demand-based logic.
        return BigDecimal.ONE;
    }
}
