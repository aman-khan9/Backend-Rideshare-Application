package com.rideshare.ride.service;

import com.rideshare.common.exception.ResourceNotFoundException;
import com.rideshare.ride.model.RidePool;
import com.rideshare.ride.repository.RidePoolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Service for managing pooled ride operations.
 * Handles adding riders to pool and calculating fare shares.
 */
@Service
public class RidePoolService {

    private final RidePoolRepository ridePoolRepository;

    public RidePoolService(RidePoolRepository ridePoolRepository) {
        this.ridePoolRepository = ridePoolRepository;
    }

    /**
     * Add a rider to an existing pooled ride.
     */
    @Transactional
    public RidePool addRiderToPool(Long rideId, Long riderId,
                                    Double pickupLat, Double pickupLng,
                                    Double dropoffLat, Double dropoffLng) {
        RidePool ridePool = RidePool.builder()
                .rideId(rideId)
                .riderId(riderId)
                .pickupLat(pickupLat)
                .pickupLng(pickupLng)
                .dropoffLat(dropoffLat)
                .dropoffLng(dropoffLng)
                .build();

        return ridePoolRepository.save(ridePool);
    }

    /**
     * Calculate and update fare shares for all riders in a pool.
     */
    @Transactional
    public List<RidePool> calculateFareShares(Long rideId, BigDecimal totalFare) {
        List<RidePool> poolMembers = ridePoolRepository.findByRideId(rideId);
        if (poolMembers.isEmpty()) {
            throw new ResourceNotFoundException("No pool members found for ride: " + rideId);
        }

        BigDecimal farePerRider = totalFare.divide(
                BigDecimal.valueOf(poolMembers.size()), 2, RoundingMode.HALF_UP);

        poolMembers.forEach(member -> member.setFareShare(farePerRider));
        return ridePoolRepository.saveAll(poolMembers);
    }

    /**
     * Get all riders in a pooled ride.
     */
    public List<RidePool> getPoolMembers(Long rideId) {
        return ridePoolRepository.findByRideId(rideId);
    }
}
