package com.rideshare.driver.controller;

import com.rideshare.common.dto.ApiResponse;
import com.rideshare.driver.model.DriverAssignment;
import com.rideshare.driver.service.DriverAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for driver assignment management.
 */
@RestController
@RequestMapping("/api/drivers")
@Tag(name = "Driver Assignments", description = "Driver-ride assignment management")
public class DriverAssignmentController {

    private final DriverAssignmentService driverAssignmentService;

    public DriverAssignmentController(DriverAssignmentService driverAssignmentService) {
        this.driverAssignmentService = driverAssignmentService;
    }

    @PostMapping("/assign")
    @Operation(summary = "Create a driver assignment")
    public ResponseEntity<ApiResponse<DriverAssignment>> createAssignment(
            @RequestParam Long driverId,
            @RequestParam Long rideId) {
        DriverAssignment assignment = driverAssignmentService.createAssignment(driverId, rideId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment created", assignment));
    }

    @PutMapping("/assignments/{assignmentId}/accept")
    @Operation(summary = "Accept a driver assignment")
    public ResponseEntity<ApiResponse<DriverAssignment>> acceptAssignment(
            @PathVariable Long assignmentId) {
        DriverAssignment assignment = driverAssignmentService.acceptAssignment(assignmentId);
        return ResponseEntity.ok(ApiResponse.success("Assignment accepted", assignment));
    }

    @PutMapping("/assignments/{assignmentId}/reject")
    @Operation(summary = "Reject a driver assignment")
    public ResponseEntity<ApiResponse<DriverAssignment>> rejectAssignment(
            @PathVariable Long assignmentId) {
        DriverAssignment assignment = driverAssignmentService.rejectAssignment(assignmentId);
        return ResponseEntity.ok(ApiResponse.success("Assignment rejected", assignment));
    }

    @GetMapping("/{driverId}/assignments")
    @Operation(summary = "Get all assignments for a driver")
    public ResponseEntity<ApiResponse<List<DriverAssignment>>> getAssignments(
            @PathVariable Long driverId) {
        List<DriverAssignment> assignments = driverAssignmentService.getAssignmentsForDriver(driverId);
        return ResponseEntity.ok(ApiResponse.success(assignments));
    }

    @GetMapping("/{driverId}/assignments/pending")
    @Operation(summary = "Get pending assignments for a driver")
    public ResponseEntity<ApiResponse<List<DriverAssignment>>> getPendingAssignments(
            @PathVariable Long driverId) {
        List<DriverAssignment> assignments = driverAssignmentService.getPendingAssignments(driverId);
        return ResponseEntity.ok(ApiResponse.success(assignments));
    }
}
