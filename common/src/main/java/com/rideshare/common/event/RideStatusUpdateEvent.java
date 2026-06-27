package com.rideshare.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Generic Kafka event for ride status changes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideStatusUpdateEvent implements Serializable {

    private Long rideId;
    private String previousStatus;
    private String newStatus;
    private Long updatedBy; // userId who triggered the change
    private LocalDateTime updatedAt;
}
