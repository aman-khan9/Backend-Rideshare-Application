package com.rideshare.driver.service;

import com.rideshare.common.event.DriverAssignedEvent;
import com.rideshare.common.event.RideRequestedEvent;
import com.rideshare.driver.kafka.DriverEventProducer;
import com.rideshare.driver.model.DriverAssignment;
import com.rideshare.driver.model.DriverLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for matching drivers with ride requests.
 * Uses Haversine-based proximity matching to find the nearest available driver.
 */
@Service
public class DriverMatchingService {

    private static final Logger log = LoggerFactory.getLogger(DriverMatchingService.class);
    private static final double DEFAULT_RADIUS_KM = 10.0;
    private static final int MAX_DRIVERS = 5;

    private final DriverLocationService driverLocationService;
    private final DriverAssignmentService driverAssignmentService;
    private final DriverEventProducer driverEventProducer;

    public DriverMatchingService(DriverLocationService driverLocationService,
                                  DriverAssignmentService driverAssignmentService,
                                  DriverEventProducer driverEventProducer) {
        this.driverLocationService = driverLocationService;
        this.driverAssignmentService = driverAssignmentService;
        this.driverEventProducer = driverEventProducer;
    }

    /**
     * Find and assign the nearest available driver for a ride request.
     * This is triggered asynchronously via Kafka when a new ride is requested.
     */
    @Transactional
    public void matchDriverForRide(RideRequestedEvent event) {
        log.info("Matching driver for ride: {} at ({}, {})",
                event.getRideId(), event.getPickupLat(), event.getPickupLng());

        // Find nearby drivers sorted by distance
        List<DriverLocation> nearbyDrivers = driverLocationService.findNearbyDrivers(
                event.getPickupLat(), event.getPickupLng(), DEFAULT_RADIUS_KM, MAX_DRIVERS);

        if (nearbyDrivers.isEmpty()) {
            log.warn("No available drivers found within {}km for ride: {}",
                    DEFAULT_RADIUS_KM, event.getRideId());
            return;
        }

        // Assign the nearest driver
        DriverLocation nearestDriver = nearbyDrivers.get(0);
        log.info("Nearest driver found: {} at ({}, {}) for ride: {}",
                nearestDriver.getDriverId(),
                nearestDriver.getLatitude(), nearestDriver.getLongitude(),
                event.getRideId());

        // Create assignment
        DriverAssignment assignment = driverAssignmentService.createAssignment(
                nearestDriver.getDriverId(), event.getRideId());

        // Calculate estimated arrival time (~2 min per km)
        double distanceKm = calculateDistance(
                event.getPickupLat(), event.getPickupLng(),
                nearestDriver.getLatitude(), nearestDriver.getLongitude());
        int estimatedArrivalMins = Math.max(1, (int) Math.ceil(distanceKm * 2));

        // Publish driver assigned event
        driverEventProducer.publishDriverAssigned(
                DriverAssignedEvent.builder()
                        .rideId(event.getRideId())
                        .driverId(nearestDriver.getDriverId())
                        .driverLat(nearestDriver.getLatitude())
                        .driverLng(nearestDriver.getLongitude())
                        .estimatedArrivalMins(estimatedArrivalMins)
                        .assignedAt(LocalDateTime.now())
                        .build()
        );

        log.info("Driver {} assigned to ride {} with ETA {} mins",
                nearestDriver.getDriverId(), event.getRideId(), estimatedArrivalMins);
    }

    /**
     * Calculate distance using Haversine formula.
     */
    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
}
