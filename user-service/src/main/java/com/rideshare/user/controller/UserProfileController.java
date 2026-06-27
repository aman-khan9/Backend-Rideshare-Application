package com.rideshare.user.controller;

import com.rideshare.common.dto.ApiResponse;
import com.rideshare.common.dto.UserDTO;
import com.rideshare.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for rider profile management.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Profiles", description = "Rider profile management operations")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping
    @Operation(summary = "Create user profile")
    public ResponseEntity<ApiResponse<UserDTO>> createProfile(@RequestBody UserDTO userDTO) {
        UserDTO created = userProfileService.createProfile(userDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Profile created successfully", created));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by user ID")
    public ResponseEntity<ApiResponse<UserDTO>> getProfile(@PathVariable Long userId) {
        UserDTO profile = userProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user profile")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(@PathVariable Long userId,
                                                               @RequestBody UserDTO userDTO) {
        UserDTO updated = userProfileService.updateProfile(userId, userDTO);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }

    @GetMapping
    @Operation(summary = "Get all user profiles")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllProfiles() {
        List<UserDTO> profiles = userProfileService.getAllProfiles();
        return ResponseEntity.ok(ApiResponse.success(profiles));
    }
}
