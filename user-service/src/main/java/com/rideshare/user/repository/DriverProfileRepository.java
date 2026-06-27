package com.rideshare.user.repository;

import com.rideshare.user.model.DriverProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverProfileRepository extends JpaRepository<DriverProfile, Long> {

    Optional<DriverProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<DriverProfile> findByIsAvailableTrue();

    /**
     * Find available drivers within a radius using Haversine formula.
     * Uses efficient SQL to compute distances and sort by proximity.
     */
    @Query(value = """
            SELECT d.* FROM driver_profiles d
            WHERE d.is_available = true
            AND d.current_lat IS NOT NULL
            AND d.current_lng IS NOT NULL
            AND (6371 * acos(
                cos(radians(:lat)) * cos(radians(d.current_lat)) *
                cos(radians(d.current_lng) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(d.current_lat))
            )) <= :radiusKm
            ORDER BY (6371 * acos(
                cos(radians(:lat)) * cos(radians(d.current_lat)) *
                cos(radians(d.current_lng) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(d.current_lat))
            )) ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<DriverProfile> findNearbyAvailableDrivers(
            @Param("lat") Double latitude,
            @Param("lng") Double longitude,
            @Param("radiusKm") Double radiusKm,
            @Param("limit") Integer limit);
}
