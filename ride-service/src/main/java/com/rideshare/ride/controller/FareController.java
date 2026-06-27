package com.rideshare.ride.controller;

import com.rideshare.common.dto.ApiResponse;
import com.rideshare.common.dto.FareEstimateRequest;
import com.rideshare.common.dto.FareEstimateResponse;
import com.rideshare.ride.service.FareEstimationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for fare estimation.
 */
@RestController
@RequestMapping("/api/rides")
@Tag(name = "Fare Estimation", description = "Fare calculation and estimation endpoints")
public class FareController {

    private final FareEstimationService fareEstimationService;

    public FareController(FareEstimationService fareEstimationService) {
        this.fareEstimationService = fareEstimationService;
    }

    @PostMapping("/estimate-fare")
    @Operation(summary = "Estimate ride fare",
               description = "Calculates estimated fare based on pickup/dropoff coordinates and ride type")
    public ResponseEntity<ApiResponse<FareEstimateResponse>> estimateFare(
            @Valid @RequestBody FareEstimateRequest request) {
        FareEstimateResponse estimate = fareEstimationService.estimateFare(request);
        return ResponseEntity.ok(ApiResponse.success("Fare estimated successfully", estimate));
    }
}
