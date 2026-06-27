package com.rideshare.driver.repository;

import com.rideshare.driver.model.DriverLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverLocationRepository extends JpaRepository<DriverLocation, Long> {

    Optional<DriverLocation> findByDriverId(Long driverId);

    /**
     * Find nearby driver locations using Haversine formula.
     * Returns drivers sorted by proximity within the given radius.
     */
    @Query(value = """
            SELECT dl.* FROM driver_locations dl
            WHERE (6371 * acos(
                cos(radians(:lat)) * cos(radians(dl.latitude)) *
                cos(radians(dl.longitude) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(dl.latitude))
            )) <= :radiusKm
            ORDER BY (6371 * acos(
                cos(radians(:lat)) * cos(radians(dl.latitude)) *
                cos(radians(dl.longitude) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(dl.latitude))
            )) ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<DriverLocation> findNearbyDrivers(
            @Param("lat") Double latitude,
            @Param("lng") Double longitude,
            @Param("radiusKm") Double radiusKm,
            @Param("limit") Integer limit);
}
