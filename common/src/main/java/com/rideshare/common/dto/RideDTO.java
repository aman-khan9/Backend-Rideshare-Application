package com.rideshare.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for ride data transfer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideDTO {

    private Long id;
    private Long riderId;
    private Long driverId;

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLat;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLng;

    @NotNull(message = "Dropoff latitude is required")
    private Double dropoffLat;

    @NotNull(message = "Dropoff longitude is required")
    private Double dropoffLng;

    private String pickupAddress;
    private String dropoffAddress;

    private String status;
    private String rideType; // STANDARD, POOL

    private BigDecimal fare;
    private BigDecimal distanceKm;
    private Integer estimatedDurationMins;

    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
