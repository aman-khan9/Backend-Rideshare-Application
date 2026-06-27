package com.rideshare.ride.repository;

import com.rideshare.ride.model.RidePool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RidePoolRepository extends JpaRepository<RidePool, Long> {

    List<RidePool> findByRideId(Long rideId);

    List<RidePool> findByRiderId(Long riderId);
}
