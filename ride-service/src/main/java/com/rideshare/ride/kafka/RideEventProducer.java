package com.rideshare.ride.kafka;

import com.rideshare.common.event.RideCompletedEvent;
import com.rideshare.common.event.RideRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer for publishing ride-related events.
 * Gracefully handles cases where Kafka is not available.
 */
@Component
public class RideEventProducer {

    private static final Logger log = LoggerFactory.getLogger(RideEventProducer.class);
    private static final String RIDE_REQUESTED_TOPIC = "ride-requested";
    private static final String RIDE_COMPLETED_TOPIC = "ride-completed";

    @Autowired(required = false)
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish a ride requested event for driver matching.
     */
    public void publishRideRequested(RideRequestedEvent event) {
        if (kafkaTemplate == null) {
            log.warn("Kafka not available — ride requested event for ride {} will be skipped", event.getRideId());
            return;
        }

        log.info("Publishing ride requested event for ride: {}", event.getRideId());

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(RIDE_REQUESTED_TOPIC, String.valueOf(event.getRideId()), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish ride requested event for ride: {}", event.getRideId(), ex);
            } else {
                log.info("Ride requested event published successfully for ride: {}, partition: {}, offset: {}",
                        event.getRideId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }

    /**
     * Publish a ride completed event for analytics and driver availability update.
     */
    public void publishRideCompleted(RideCompletedEvent event) {
        if (kafkaTemplate == null) {
            log.warn("Kafka not available — ride completed event for ride {} will be skipped", event.getRideId());
            return;
        }

        log.info("Publishing ride completed event for ride: {}", event.getRideId());

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(RIDE_COMPLETED_TOPIC, String.valueOf(event.getRideId()), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish ride completed event for ride: {}", event.getRideId(), ex);
            } else {
                log.info("Ride completed event published successfully for ride: {}", event.getRideId());
            }
        });
    }
}
