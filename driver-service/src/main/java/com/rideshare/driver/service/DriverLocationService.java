package com.rideshare.driver.service;

import com.rideshare.driver.model.DriverLocation;
import com.rideshare.driver.repository.DriverLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing driver location updates and lookups.
 */
@Service
public class DriverLocationService {

    private final DriverLocationRepository driverLocationRepository;

    public DriverLocationService(DriverLocationRepository driverLocationRepository) {
        this.driverLocationRepository = driverLocationRepository;
    }

    /**
     * Update or create a driver's location.
     */
    @Transactional
    public DriverLocation updateLocation(Long driverId, Double latitude, Double longitude) {
        Optional<DriverLocation> existing = driverLocationRepository.findByDriverId(driverId);

        DriverLocation location;
        if (existing.isPresent()) {
            location = existing.get();
            location.setLatitude(latitude);
            location.setLongitude(longitude);
        } else {
            location = DriverLocation.builder()
                    .driverId(driverId)
                    .latitude(latitude)
                    .longitude(longitude)
                    .build();
        }

        return driverLocationRepository.save(location);
    }

    /**
     * Get a driver's current location.
     */
    public Optional<DriverLocation> getLocation(Long driverId) {
        return driverLocationRepository.findByDriverId(driverId);
    }

    /**
     * Find nearby drivers within a radius.
     */
    public List<DriverLocation> findNearbyDrivers(Double latitude, Double longitude,
                                                    Double radiusKm, Integer limit) {
        return driverLocationRepository.findNearbyDrivers(latitude, longitude, radiusKm, limit);
    }
}
