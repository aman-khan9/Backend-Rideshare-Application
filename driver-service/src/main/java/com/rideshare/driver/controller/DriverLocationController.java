package com.rideshare.driver.controller;

import com.rideshare.common.dto.ApiResponse;
import com.rideshare.driver.model.DriverLocation;
import com.rideshare.driver.service.DriverLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for driver location tracking.
 */
@RestController
@RequestMapping("/api/drivers")
@Tag(name = "Driver Location", description = "Real-time driver location tracking and proximity search")
public class DriverLocationController {

    private final DriverLocationService driverLocationService;

    public DriverLocationController(DriverLocationService driverLocationService) {
        this.driverLocationService = driverLocationService;
    }

    @PutMapping("/{driverId}/location")
    @Operation(summary = "Update driver location", description = "Updates the real-time location of a driver")
    public ResponseEntity<ApiResponse<DriverLocation>> updateLocation(
            @PathVariable Long driverId,
            @RequestParam Double lat,
            @RequestParam Double lng) {
        DriverLocation location = driverLocationService.updateLocation(driverId, lat, lng);
        return ResponseEntity.ok(ApiResponse.success("Location updated", location));
    }

    @GetMapping("/{driverId}/location")
    @Operation(summary = "Get driver location")
    public ResponseEntity<ApiResponse<DriverLocation>> getLocation(@PathVariable Long driverId) {
        return driverLocationService.getLocation(driverId)
                .map(location -> ResponseEntity.ok(ApiResponse.success(location)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby drivers",
               description = "Uses Haversine formula to find drivers within a radius, sorted by proximity")
    public ResponseEntity<ApiResponse<List<DriverLocation>>> getNearbyDrivers(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radiusKm,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<DriverLocation> drivers = driverLocationService.findNearbyDrivers(lat, lng, radiusKm, limit);
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }
}
