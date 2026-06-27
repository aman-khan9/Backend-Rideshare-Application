package com.rideshare.user.service;

import com.rideshare.common.dto.UserDTO;
import com.rideshare.common.exception.BadRequestException;
import com.rideshare.common.exception.ResourceNotFoundException;
import com.rideshare.user.model.UserProfile;
import com.rideshare.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing rider user profiles.
 */
@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    /**
     * Create a new user profile.
     */
    @Transactional
    public UserDTO createProfile(UserDTO userDTO) {
        if (userProfileRepository.existsByUserId(userDTO.getUserId())) {
            throw new BadRequestException("Profile already exists for user: " + userDTO.getUserId());
        }

        UserProfile profile = UserProfile.builder()
                .userId(userDTO.getUserId())
                .firstName(userDTO.getFirstName())
                .lastName(userDTO.getLastName())
                .phone(userDTO.getPhone())
                .address(userDTO.getAddress())
                .profileImageUrl(userDTO.getProfileImageUrl())
                .build();

        profile = userProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    /**
     * Get user profile by user ID.
     */
    public UserDTO getProfileByUserId(Long userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", "userId", userId));
        return mapToDTO(profile);
    }

    /**
     * Update user profile.
     */
    @Transactional
    public UserDTO updateProfile(Long userId, UserDTO userDTO) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", "userId", userId));

        if (userDTO.getFirstName() != null) profile.setFirstName(userDTO.getFirstName());
        if (userDTO.getLastName() != null) profile.setLastName(userDTO.getLastName());
        if (userDTO.getPhone() != null) profile.setPhone(userDTO.getPhone());
        if (userDTO.getAddress() != null) profile.setAddress(userDTO.getAddress());
        if (userDTO.getProfileImageUrl() != null) profile.setProfileImageUrl(userDTO.getProfileImageUrl());

        profile = userProfileRepository.save(profile);
        return mapToDTO(profile);
    }

    /**
     * Get all user profiles.
     */
    public List<UserDTO> getAllProfiles() {
        return userProfileRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private UserDTO mapToDTO(UserProfile profile) {
        return UserDTO.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .phone(profile.getPhone())
                .rating(profile.getRating())
                .profileImageUrl(profile.getProfileImageUrl())
                .address(profile.getAddress())
                .build();
    }
}
