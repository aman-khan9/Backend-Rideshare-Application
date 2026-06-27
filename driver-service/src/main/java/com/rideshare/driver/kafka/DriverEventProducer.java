package com.rideshare.driver.kafka;

import com.rideshare.common.event.DriverAssignedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka producer for publishing driver-related events.
 * Gracefully handles cases where Kafka is not available.
 */
@Component
public class DriverEventProducer {

    private static final Logger log = LoggerFactory.getLogger(DriverEventProducer.class);
    private static final String DRIVER_ASSIGNED_TOPIC = "driver-assigned";

    @Autowired(required = false)
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish a driver assigned event after successful matching.
     */
    public void publishDriverAssigned(DriverAssignedEvent event) {
        if (kafkaTemplate == null) {
            log.warn("Kafka not available — driver assigned event for ride {} will be skipped", event.getRideId());
            return;
        }

        log.info("Publishing driver assigned event for ride: {}, driver: {}",
                event.getRideId(), event.getDriverId());

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(DRIVER_ASSIGNED_TOPIC, String.valueOf(event.getRideId()), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish driver assigned event for ride: {}", event.getRideId(), ex);
            } else {
                log.info("Driver assigned event published successfully for ride: {}, partition: {}, offset: {}",
                        event.getRideId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
