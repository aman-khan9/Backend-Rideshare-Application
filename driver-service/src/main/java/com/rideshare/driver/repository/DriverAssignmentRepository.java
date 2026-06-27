package com.rideshare.driver.repository;

import com.rideshare.driver.model.DriverAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverAssignmentRepository extends JpaRepository<DriverAssignment, Long> {

    List<DriverAssignment> findByDriverId(Long driverId);

    List<DriverAssignment> findByRideId(Long rideId);

    Optional<DriverAssignment> findByDriverIdAndRideId(Long driverId, Long rideId);

    List<DriverAssignment> findByDriverIdAndStatus(Long driverId, DriverAssignment.AssignmentStatus status);
}
