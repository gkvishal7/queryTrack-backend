package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.ApiResponse;
import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.LogoutRequest;
import com.vishal.queryTrack.dto.request.RefreshRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.services.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService service) {
        this.authService = service;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request) {
        logger.info("Register request received for email: {}", request.getEmailId());
        AuthResponse authResponse = authService.register(request);
        logger.info("Registration successful for email: {}", request.getEmailId());

        ApiResponse<AuthResponse> ApiResponse = new ApiResponse<>("User registered successfully", authResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        logger.info("Login request received for email: {}", request.getEmailId());
        AuthResponse authResponse = authService.login(request);
        logger.info("Login successful for email: {}", request.getEmailId());

        ApiResponse<AuthResponse> ApiResponse = new ApiResponse<>("Login successful", authResponse);

        return ResponseEntity.ok(ApiResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(@RequestBody LogoutRequest request) {
        logger.info("Logout request received");
        logger.info("Logging from controller : {}", request.getRefreshToken());
        String message = authService.logout(request.getRefreshToken());
        logger.info("Logout successful");

        ApiResponse<String> ApiResponse = new ApiResponse<>(message, null);

        return ResponseEntity.ok(ApiResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody RefreshRequest refreshToken) {
        logger.info("Token refresh request received");
        AuthResponse authResponse = authService.refresh(refreshToken);
        logger.info("Token refresh successful");

        ApiResponse<AuthResponse> ApiResponse = new ApiResponse<>("Token refreshed successfully", authResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse);
    }
}
