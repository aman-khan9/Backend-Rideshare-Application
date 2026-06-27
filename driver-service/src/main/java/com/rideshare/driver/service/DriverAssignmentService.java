package com.rideshare.driver.service;

import com.rideshare.common.exception.BadRequestException;
import com.rideshare.common.exception.ResourceNotFoundException;
import com.rideshare.driver.model.DriverAssignment;
import com.rideshare.driver.repository.DriverAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing driver-ride assignments.
 */
@Service
public class DriverAssignmentService {

    private final DriverAssignmentRepository driverAssignmentRepository;

    public DriverAssignmentService(DriverAssignmentRepository driverAssignmentRepository) {
        this.driverAssignmentRepository = driverAssignmentRepository;
    }

    /**
     * Create a new driver assignment.
     */
    @Transactional
    public DriverAssignment createAssignment(Long driverId, Long rideId) {
        DriverAssignment assignment = DriverAssignment.builder()
                .driverId(driverId)
                .rideId(rideId)
                .status(DriverAssignment.AssignmentStatus.PENDING)
                .build();

        return driverAssignmentRepository.save(assignment);
    }

    /**
     * Accept a driver assignment.
     */
    @Transactional
    public DriverAssignment acceptAssignment(Long assignmentId) {
        DriverAssignment assignment = driverAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverAssignment", "id", assignmentId));

        if (assignment.getStatus() != DriverAssignment.AssignmentStatus.PENDING) {
            throw new BadRequestException("Assignment is not in PENDING status");
        }

        assignment.setStatus(DriverAssignment.AssignmentStatus.ACCEPTED);
        return driverAssignmentRepository.save(assignment);
    }

    /**
     * Reject a driver assignment.
     */
    @Transactional
    public DriverAssignment rejectAssignment(Long assignmentId) {
        DriverAssignment assignment = driverAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverAssignment", "id", assignmentId));

        assignment.setStatus(DriverAssignment.AssignmentStatus.REJECTED);
        return driverAssignmentRepository.save(assignment);
    }

    /**
     * Complete a driver assignment.
     */
    @Transactional
    public DriverAssignment completeAssignment(Long driverId, Long rideId) {
        DriverAssignment assignment = driverAssignmentRepository.findByDriverIdAndRideId(driverId, rideId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverAssignment", "driverId/rideId",
                        driverId + "/" + rideId));

        assignment.setStatus(DriverAssignment.AssignmentStatus.COMPLETED);
        return driverAssignmentRepository.save(assignment);
    }

    /**
     * Get all assignments for a driver.
     */
    public List<DriverAssignment> getAssignmentsForDriver(Long driverId) {
        return driverAssignmentRepository.findByDriverId(driverId);
    }

    /**
     * Get pending assignments for a driver.
     */
    public List<DriverAssignment> getPendingAssignments(Long driverId) {
        return driverAssignmentRepository.findByDriverIdAndStatus(driverId,
                DriverAssignment.AssignmentStatus.PENDING);
    }
}
