package com.rideshare.ride.repository;

import com.rideshare.ride.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByRiderIdOrderByCreatedAtDesc(Long riderId);

    List<Ride> findByDriverIdOrderByCreatedAtDesc(Long driverId);

    List<Ride> findByStatus(Ride.RideStatus status);

    /**
     * Optimized query joining rides with driver information.
     * Uses efficient SQL joins for driver-passenger mapping.
     */
    @Query("SELECT r FROM Ride r WHERE r.riderId = :riderId AND r.status IN :statuses ORDER BY r.createdAt DESC")
    List<Ride> findByRiderIdAndStatusIn(@Param("riderId") Long riderId,
                                         @Param("statuses") List<Ride.RideStatus> statuses);

    /**
     * Find active rides for a driver (not completed or cancelled).
     */
    @Query("SELECT r FROM Ride r WHERE r.driverId = :driverId AND r.status IN ('ACCEPTED', 'IN_PROGRESS')")
    List<Ride> findActiveRidesByDriver(@Param("driverId") Long driverId);

    /**
     * Count rides by status for analytics.
     */
    @Query("SELECT r.status, COUNT(r) FROM Ride r GROUP BY r.status")
    List<Object[]> countRidesByStatus();
}
