package com.rideshare.ride.controller;

import com.rideshare.common.dto.ApiResponse;
import com.rideshare.common.dto.RideDTO;
import com.rideshare.ride.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for ride booking and management.
 */
@RestController
@RequestMapping("/api/rides")
@Tag(name = "Rides", description = "Ride booking, status management, and ride history")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping
    @Operation(summary = "Create a new ride", description = "Books a new ride and triggers driver matching via Kafka")
    public ResponseEntity<ApiResponse<RideDTO>> createRide(@Valid @RequestBody RideDTO rideDTO) {
        RideDTO created = rideService.createRide(rideDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ride created successfully", created));
    }

    @GetMapping("/{rideId}")
    @Operation(summary = "Get ride by ID")
    public ResponseEntity<ApiResponse<RideDTO>> getRide(@PathVariable Long rideId) {
        RideDTO ride = rideService.getRideById(rideId);
        return ResponseEntity.ok(ApiResponse.success(ride));
    }

    @PutMapping("/{rideId}/status")
    @Operation(summary = "Update ride status", description = "Valid transitions: REQUESTED→ACCEPTED→IN_PROGRESS→COMPLETED")
    public ResponseEntity<ApiResponse<RideDTO>> updateRideStatus(@PathVariable Long rideId,
                                                                   @RequestParam String status) {
        RideDTO updated = rideService.updateRideStatus(rideId, status);
        return ResponseEntity.ok(ApiResponse.success("Ride status updated", updated));
    }

    @PostMapping("/{rideId}/cancel")
    @Operation(summary = "Cancel a ride")
    public ResponseEntity<ApiResponse<RideDTO>> cancelRide(@PathVariable Long rideId) {
        RideDTO cancelled = rideService.cancelRide(rideId);
        return ResponseEntity.ok(ApiResponse.success("Ride cancelled", cancelled));
    }

    @GetMapping("/history/{riderId}")
    @Operation(summary = "Get ride history for a rider")
    public ResponseEntity<ApiResponse<List<RideDTO>>> getRideHistory(@PathVariable Long riderId) {
        List<RideDTO> history = rideService.getRideHistory(riderId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/driver/{driverId}/active")
    @Operation(summary = "Get active rides for a driver")
    public ResponseEntity<ApiResponse<List<RideDTO>>> getActiveRides(@PathVariable Long driverId) {
        List<RideDTO> activeRides = rideService.getActiveRidesForDriver(driverId);
        return ResponseEntity.ok(ApiResponse.success(activeRides));
    }
}
