package com.rideshare.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Kafka event published when a new ride is requested.
 * Consumed by Driver Service for driver matching.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestedEvent implements Serializable {

    private Long rideId;
    private Long riderId;
    private Double pickupLat;
    private Double pickupLng;
    private Double dropoffLat;
    private Double dropoffLng;
    private String rideType;
    private LocalDateTime requestedAt;
}
