package com.rideshare.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for driver data transfer between services.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverDTO {

    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String licenseNumber;
    private String vehicleType;
    private String vehicleNumber;
    private Boolean isAvailable;
    private Double currentLat;
    private Double currentLng;
    private Double rating;
    private Double distanceKm; // distance from rider (computed field)
}
