package com.dietplanner.controller;

import com.dietplanner.dto.ProfileRequest;
import com.dietplanner.dto.StandardResponse;
import com.dietplanner.dto.UserResponse;
import com.dietplanner.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping
    public ResponseEntity<StandardResponse<UserResponse>> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        UserResponse response = profileService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(StandardResponse.success(response, "Profile retrieved successfully"));
    }

    @PutMapping
    public ResponseEntity<StandardResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ProfileRequest request) {
        UserResponse response = profileService.updateProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(StandardResponse.success(response, "Profile updated successfully"));
    }
}
