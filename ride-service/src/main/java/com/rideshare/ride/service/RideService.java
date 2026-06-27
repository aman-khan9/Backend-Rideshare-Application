package com.rideshare.ride.service;

import com.rideshare.common.dto.FareEstimateRequest;
import com.rideshare.common.dto.FareEstimateResponse;
import com.rideshare.common.dto.RideDTO;
import com.rideshare.common.event.RideCompletedEvent;
import com.rideshare.common.event.RideRequestedEvent;
import com.rideshare.common.exception.BadRequestException;
import com.rideshare.common.exception.ResourceNotFoundException;
import com.rideshare.ride.kafka.RideEventProducer;
import com.rideshare.ride.model.Ride;
import com.rideshare.ride.repository.RideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core service for ride lifecycle management.
 * Handles ride creation, status updates, and integrates with Kafka for async processing.
 */
@Service
public class RideService {

    private final RideRepository rideRepository;
    private final FareEstimationService fareEstimationService;
    private final RideEventProducer rideEventProducer;

    public RideService(RideRepository rideRepository,
                       FareEstimationService fareEstimationService,
                       RideEventProducer rideEventProducer) {
        this.rideRepository = rideRepository;
        this.fareEstimationService = fareEstimationService;
        this.rideEventProducer = rideEventProducer;
    }

    /**
     * Create a new ride request and publish event for driver matching.
     */
    @Transactional
    public RideDTO createRide(RideDTO rideDTO) {
        // Calculate fare estimate
        FareEstimateResponse fareEstimate = fareEstimationService.estimateFare(
                FareEstimateRequest.builder()
                        .pickupLat(rideDTO.getPickupLat())
                        .pickupLng(rideDTO.getPickupLng())
                        .dropoffLat(rideDTO.getDropoffLat())
                        .dropoffLng(rideDTO.getDropoffLng())
                        .rideType(rideDTO.getRideType() != null ? rideDTO.getRideType() : "STANDARD")
                        .build()
        );

        Ride.RideType rideType = Ride.RideType.STANDARD;
        if (rideDTO.getRideType() != null) {
            try {
                rideType = Ride.RideType.valueOf(rideDTO.getRideType().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid ride type: " + rideDTO.getRideType());
            }
        }

        Ride ride = Ride.builder()
                .riderId(rideDTO.getRiderId())
                .pickupLat(rideDTO.getPickupLat())
                .pickupLng(rideDTO.getPickupLng())
                .dropoffLat(rideDTO.getDropoffLat())
                .dropoffLng(rideDTO.getDropoffLng())
                .pickupAddress(rideDTO.getPickupAddress())
                .dropoffAddress(rideDTO.getDropoffAddress())
                .status(Ride.RideStatus.REQUESTED)
                .rideType(rideType)
                .fare(fareEstimate.getEstimatedFare())
                .distanceKm(fareEstimate.getDistanceKm())
                .estimatedDurationMins(fareEstimate.getEstimatedDurationMins())
                .build();

        ride = rideRepository.save(ride);

        // Publish ride requested event for driver matching via Kafka
        rideEventProducer.publishRideRequested(
                RideRequestedEvent.builder()
                        .rideId(ride.getId())
                        .riderId(ride.getRiderId())
                        .pickupLat(ride.getPickupLat())
                        .pickupLng(ride.getPickupLng())
                        .dropoffLat(ride.getDropoffLat())
                        .dropoffLng(ride.getDropoffLng())
                        .rideType(ride.getRideType().name())
                        .requestedAt(ride.getCreatedAt())
                        .build()
        );

        return mapToDTO(ride);
    }

    /**
     * Get ride by ID.
     */
    public RideDTO getRideById(Long rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));
        return mapToDTO(ride);
    }

    /**
     * Update ride status.
     */
    @Transactional
    public RideDTO updateRideStatus(Long rideId, String status) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));

        Ride.RideStatus newStatus;
        try {
            newStatus = Ride.RideStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + status);
        }

        // Validate status transition
        validateStatusTransition(ride.getStatus(), newStatus);

        ride.setStatus(newStatus);

        if (newStatus == Ride.RideStatus.COMPLETED) {
            ride.setCompletedAt(LocalDateTime.now());

            // Publish ride completed event
            rideEventProducer.publishRideCompleted(
                    RideCompletedEvent.builder()
                            .rideId(ride.getId())
                            .riderId(ride.getRiderId())
                            .driverId(ride.getDriverId())
                            .fare(ride.getFare())
                            .distanceKm(ride.getDistanceKm())
                            .durationMins(ride.getEstimatedDurationMins())
                            .rideType(ride.getRideType().name())
                            .completedAt(ride.getCompletedAt())
                            .build()
            );
        }

        ride = rideRepository.save(ride);
        return mapToDTO(ride);
    }

    /**
     * Assign a driver to a ride (called when DriverAssignedEvent is consumed).
     */
    @Transactional
    public RideDTO assignDriver(Long rideId, Long driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));

        ride.setDriverId(driverId);
        ride.setStatus(Ride.RideStatus.ACCEPTED);
        ride = rideRepository.save(ride);
        return mapToDTO(ride);
    }

    /**
     * Get ride history for a rider.
     */
    public List<RideDTO> getRideHistory(Long riderId) {
        return rideRepository.findByRiderIdOrderByCreatedAtDesc(riderId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get active rides for a driver.
     */
    public List<RideDTO> getActiveRidesForDriver(Long driverId) {
        return rideRepository.findActiveRidesByDriver(driverId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cancel a ride.
     */
    @Transactional
    public RideDTO cancelRide(Long rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));

        if (ride.getStatus() == Ride.RideStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed ride");
        }
        if (ride.getStatus() == Ride.RideStatus.CANCELLED) {
            throw new BadRequestException("Ride is already cancelled");
        }

        ride.setStatus(Ride.RideStatus.CANCELLED);
        ride = rideRepository.save(ride);
        return mapToDTO(ride);
    }

    private void validateStatusTransition(Ride.RideStatus current, Ride.RideStatus next) {
        boolean valid = switch (current) {
            case REQUESTED -> next == Ride.RideStatus.ACCEPTED || next == Ride.RideStatus.CANCELLED;
            case ACCEPTED -> next == Ride.RideStatus.IN_PROGRESS || next == Ride.RideStatus.CANCELLED;
            case IN_PROGRESS -> next == Ride.RideStatus.COMPLETED || next == Ride.RideStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };

        if (!valid) {
            throw new BadRequestException(
                    String.format("Invalid status transition: %s -> %s", current, next));
        }
    }

    private RideDTO mapToDTO(Ride ride) {
        return RideDTO.builder()
                .id(ride.getId())
                .riderId(ride.getRiderId())
                .driverId(ride.getDriverId())
                .pickupLat(ride.getPickupLat())
                .pickupLng(ride.getPickupLng())
                .dropoffLat(ride.getDropoffLat())
                .dropoffLng(ride.getDropoffLng())
                .pickupAddress(ride.getPickupAddress())
                .dropoffAddress(ride.getDropoffAddress())
                .status(ride.getStatus().name())
                .rideType(ride.getRideType().name())
                .fare(ride.getFare())
                .distanceKm(ride.getDistanceKm())
                .estimatedDurationMins(ride.getEstimatedDurationMins())
                .createdAt(ride.getCreatedAt())
                .completedAt(ride.getCompletedAt())
                .build();
    }
}
