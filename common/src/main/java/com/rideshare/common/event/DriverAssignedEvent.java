package com.rideshare.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Kafka event published when a driver is assigned to a ride.
 * Consumed by Ride Service to update the ride with the assigned driver.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverAssignedEvent implements Serializable {

    private Long rideId;
    private Long driverId;
    private String driverName;
    private String vehicleNumber;
    private String vehicleType;
    private Double driverLat;
    private Double driverLng;
    private Integer estimatedArrivalMins;
    private LocalDateTime assignedAt;
}
