package com.rideshare.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Kafka event published when a ride is completed.
 * Used for analytics, billing, and driver availability updates.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideCompletedEvent implements Serializable {

    private Long rideId;
    private Long riderId;
    private Long driverId;
    private BigDecimal fare;
    private BigDecimal distanceKm;
    private Integer durationMins;
    private String rideType;
    private LocalDateTime completedAt;
}
