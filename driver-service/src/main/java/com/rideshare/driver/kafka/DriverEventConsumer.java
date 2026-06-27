package com.rideshare.driver.kafka;

import com.rideshare.common.event.RideCompletedEvent;
import com.rideshare.common.event.RideRequestedEvent;
import com.rideshare.driver.service.DriverAssignmentService;
import com.rideshare.driver.service.DriverMatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for driver-related events.
 * Only activates when KafkaTemplate is available.
 */
@Component
@ConditionalOnBean(KafkaTemplate.class)
public class DriverEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(DriverEventConsumer.class);

    private final DriverMatchingService driverMatchingService;
    private final DriverAssignmentService driverAssignmentService;

    public DriverEventConsumer(DriverMatchingService driverMatchingService,
                                DriverAssignmentService driverAssignmentService) {
        this.driverMatchingService = driverMatchingService;
        this.driverAssignmentService = driverAssignmentService;
    }

    @KafkaListener(topics = "ride-requested", groupId = "driver-service-group")
    public void handleRideRequested(RideRequestedEvent event) {
        log.info("Received ride requested event for ride: {}", event.getRideId());
        try {
            driverMatchingService.matchDriverForRide(event);
        } catch (Exception e) {
            log.error("Failed to match driver for ride: {}: {}", event.getRideId(), e.getMessage());
        }
    }

    @KafkaListener(topics = "ride-completed", groupId = "driver-service-group")
    public void handleRideCompleted(RideCompletedEvent event) {
        log.info("Received ride completed event for ride: {}, driver: {}",
                event.getRideId(), event.getDriverId());
        try {
            driverAssignmentService.completeAssignment(event.getDriverId(), event.getRideId());
        } catch (Exception e) {
            log.error("Failed to process ride completion for ride: {}: {}",
                    event.getRideId(), e.getMessage());
        }
    }
}
