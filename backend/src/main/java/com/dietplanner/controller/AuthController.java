package com.dietplanner.controller;

import com.dietplanner.dto.*;
import com.dietplanner.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<StandardResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.ok(StandardResponse.success(response, "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<StandardResponse<JwtResponse>> login(
            @Valid @RequestBody LoginRequest request, 
            HttpServletResponse response) {
        JwtResponse jwtResponse = authService.login(request);
        
        // Store refresh token as httpOnly cookie
        Cookie cookie = new Cookie("refreshToken", jwtResponse.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // Set to true in production with HTTPS
        cookie.setPath("/api/v1/auth"); // Accessible to refresh and logout
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days in seconds
        response.addCookie(cookie);
        
        return ResponseEntity.ok(StandardResponse.success(jwtResponse, "Login successful"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<StandardResponse<JwtResponse>> refresh(
            HttpServletRequest request, 
            HttpServletResponse response,
            @RequestBody(required = false) TokenRefreshRequest refreshRequest) {
        
        String refreshToken = null;
        
        // Try to read from Request Body first
        if (refreshRequest != null && refreshRequest.getRefreshToken() != null) {
            refreshToken = refreshRequest.getRefreshToken();
        } else if (request.getCookies() != null) {
            // Fallback to Cookies
            refreshToken = Arrays.stream(request.getCookies())
                    .filter(c -> "refreshToken".equals(c.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .orElse(null);
        }

        if (refreshToken == null) {
            return ResponseEntity.badRequest().body(StandardResponse.error("BAD_REQUEST", "Refresh token is missing"));
        }

        JwtResponse jwtResponse = authService.refresh(refreshToken);
        
        // Update refresh token cookie
        Cookie cookie = new Cookie("refreshToken", jwtResponse.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);

        return ResponseEntity.ok(StandardResponse.success(jwtResponse, "Token refreshed successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<StandardResponse<Void>> logout(HttpServletResponse response) {
        // Clear refresh token cookie
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        
        return ResponseEntity.ok(StandardResponse.success(null, "Logged out successfully"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<StandardResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(StandardResponse.success(null, "OTP sent to registered email"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<StandardResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(StandardResponse.success(null, "Password reset successfully"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<StandardResponse<Void>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(StandardResponse.success(null, "Password changed successfully"));
    }
}
