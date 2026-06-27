package com.rideshare.user.controller;

import com.rideshare.common.dto.ApiResponse;
import com.rideshare.common.dto.DriverDTO;
import com.rideshare.user.service.DriverProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for driver profile management.
 */
@RestController
@RequestMapping("/api/drivers")
@Tag(name = "Driver Profiles", description = "Driver profile, availability, and location management")
public class DriverProfileController {

    private final DriverProfileService driverProfileService;

    public DriverProfileController(DriverProfileService driverProfileService) {
        this.driverProfileService = driverProfileService;
    }

    @PostMapping
    @Operation(summary = "Create driver profile")
    public ResponseEntity<ApiResponse<DriverDTO>> createDriverProfile(@RequestBody DriverDTO driverDTO) {
        DriverDTO created = driverProfileService.createDriverProfile(driverDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Driver profile created successfully", created));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get driver profile by user ID")
    public ResponseEntity<ApiResponse<DriverDTO>> getDriverProfile(@PathVariable Long userId) {
        DriverDTO profile = driverProfileService.getDriverByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update driver profile")
    public ResponseEntity<ApiResponse<DriverDTO>> updateDriverProfile(@PathVariable Long userId,
                                                                       @RequestBody DriverDTO driverDTO) {
        DriverDTO updated = driverProfileService.updateDriverProfile(userId, driverDTO);
        return ResponseEntity.ok(ApiResponse.success("Driver profile updated successfully", updated));
    }

    @PatchMapping("/{userId}/availability")
    @Operation(summary = "Toggle driver availability")
    public ResponseEntity<ApiResponse<DriverDTO>> toggleAvailability(@PathVariable Long userId,
                                                                      @RequestParam Boolean available) {
        DriverDTO updated = driverProfileService.toggleAvailability(userId, available);
        return ResponseEntity.ok(ApiResponse.success("Availability updated", updated));
    }

    @PutMapping("/{userId}/location")
    @Operation(summary = "Update driver location")
    public ResponseEntity<ApiResponse<DriverDTO>> updateLocation(@PathVariable Long userId,
                                                                   @RequestParam Double lat,
                                                                   @RequestParam Double lng) {
        DriverDTO updated = driverProfileService.updateLocation(userId, lat, lng);
        return ResponseEntity.ok(ApiResponse.success("Location updated", updated));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby available drivers")
    public ResponseEntity<ApiResponse<List<DriverDTO>>> getNearbyDrivers(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radiusKm,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<DriverDTO> drivers = driverProfileService.findNearbyDrivers(lat, lng, radiusKm, limit);
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }

    @GetMapping("/available")
    @Operation(summary = "Get all available drivers")
    public ResponseEntity<ApiResponse<List<DriverDTO>>> getAvailableDrivers() {
        List<DriverDTO> drivers = driverProfileService.getAvailableDrivers();
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }
}
