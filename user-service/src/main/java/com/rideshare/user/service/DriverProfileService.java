package com.rideshare.user.service;

import com.rideshare.common.dto.DriverDTO;
import com.rideshare.common.exception.BadRequestException;
import com.rideshare.common.exception.ResourceNotFoundException;
import com.rideshare.user.model.DriverProfile;
import com.rideshare.user.repository.DriverProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing driver profiles, availability, and location.
 */
@Service
public class DriverProfileService {

    private final DriverProfileRepository driverProfileRepository;

    public DriverProfileService(DriverProfileRepository driverProfileRepository) {
        this.driverProfileRepository = driverProfileRepository;
    }

    /**
     * Create a new driver profile.
     */
    @Transactional
    public DriverDTO createDriverProfile(DriverDTO driverDTO) {
        if (driverProfileRepository.existsByUserId(driverDTO.getUserId())) {
            throw new BadRequestException("Driver profile already exists for user: " + driverDTO.getUserId());
        }

        DriverProfile.VehicleType vehicleType;
        try {
            vehicleType = DriverProfile.VehicleType.valueOf(driverDTO.getVehicleType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid vehicle type: " + driverDTO.getVehicleType());
        }

        DriverProfile profile = DriverProfile.builder()
                .userId(driverDTO.getUserId())
                .firstName(driverDTO.getFirstName())
                .lastName(driverDTO.getLastName())
                .licenseNumber(driverDTO.getLicenseNumber())
                .vehicleType(vehicleType)
                .vehicleNumber(driverDTO.getVehicleNumber())
                .build();

        profile = driverProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    /**
     * Get driver profile by user ID.
     */
    public DriverDTO getDriverByUserId(Long userId) {
        DriverProfile profile = driverProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverProfile", "userId", userId));
        return mapToDTO(profile);
    }

    /**
     * Update driver profile.
     */
    @Transactional
    public DriverDTO updateDriverProfile(Long userId, DriverDTO driverDTO) {
        DriverProfile profile = driverProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverProfile", "userId", userId));

        if (driverDTO.getLicenseNumber() != null) profile.setLicenseNumber(driverDTO.getLicenseNumber());
        if (driverDTO.getVehicleNumber() != null) profile.setVehicleNumber(driverDTO.getVehicleNumber());
        if (driverDTO.getFirstName() != null) profile.setFirstName(driverDTO.getFirstName());
        if (driverDTO.getLastName() != null) profile.setLastName(driverDTO.getLastName());
        if (driverDTO.getVehicleType() != null) {
            profile.setVehicleType(DriverProfile.VehicleType.valueOf(driverDTO.getVehicleType().toUpperCase()));
        }

        profile = driverProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    /**
     * Toggle driver availability status.
     */
    @Transactional
    public DriverDTO toggleAvailability(Long userId, Boolean isAvailable) {
        DriverProfile profile = driverProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverProfile", "userId", userId));

        profile.setIsAvailable(isAvailable);
        profile = driverProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    /**
     * Update driver location.
     */
    @Transactional
    public DriverDTO updateLocation(Long userId, Double lat, Double lng) {
        DriverProfile profile = driverProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("DriverProfile", "userId", userId));

        profile.setCurrentLat(lat);
        profile.setCurrentLng(lng);
        profile = driverProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    /**
     * Find nearby available drivers within a radius.
     */
    public List<DriverDTO> findNearbyDrivers(Double lat, Double lng, Double radiusKm, Integer limit) {
        return driverProfileRepository.findNearbyAvailableDrivers(lat, lng, radiusKm, limit)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get all available drivers.
     */
    public List<DriverDTO> getAvailableDrivers() {
        return driverProfileRepository.findByIsAvailableTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private DriverDTO mapToDTO(DriverProfile profile) {
        return DriverDTO.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .licenseNumber(profile.getLicenseNumber())
                .vehicleType(profile.getVehicleType().name())
                .vehicleNumber(profile.getVehicleNumber())
                .isAvailable(profile.getIsAvailable())
                .currentLat(profile.getCurrentLat())
                .currentLng(profile.getCurrentLng())
                .rating(profile.getRating())
                .build();
    }
}
