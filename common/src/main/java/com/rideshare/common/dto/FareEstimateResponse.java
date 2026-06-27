package com.rideshare.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for fare estimation response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FareEstimateResponse {

    private BigDecimal estimatedFare;
    private BigDecimal distanceKm;
    private Integer estimatedDurationMins;
    private String rideType;
    private BigDecimal baseFare;
    private BigDecimal perKmRate;
    private BigDecimal surgeMultiplier;
    private BigDecimal poolDiscount;
}
