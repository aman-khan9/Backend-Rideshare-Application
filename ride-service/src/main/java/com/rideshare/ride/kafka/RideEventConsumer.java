package com.rideshare.ride.kafka;

import com.rideshare.common.event.DriverAssignedEvent;
import com.rideshare.ride.service.RideService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for ride-related events.
 * Only activates when KafkaTemplate is available.
 */
@Component
@ConditionalOnBean(KafkaTemplate.class)
public class RideEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(RideEventConsumer.class);

    private final RideService rideService;

    public RideEventConsumer(RideService rideService) {
        this.rideService = rideService;
    }

    @KafkaListener(topics = "driver-assigned", groupId = "ride-service-group")
    public void handleDriverAssigned(DriverAssignedEvent event) {
        log.info("Received driver assigned event for ride: {}, driver: {}",
                event.getRideId(), event.getDriverId());
        try {
            rideService.assignDriver(event.getRideId(), event.getDriverId());
            log.info("Driver {} successfully assigned to ride {}", event.getDriverId(), event.getRideId());
        } catch (Exception e) {
            log.error("Failed to assign driver {} to ride {}: {}",
                    event.getDriverId(), event.getRideId(), e.getMessage());
        }
    }
}
