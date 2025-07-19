package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.services.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/public")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService service) {
        this.authService = service;
    }

    @PostMapping("/register")
    public ResponseEntity<GenericResponse<AuthResponse>> register(@RequestBody RegisterRequest request) {
        logger.info("Register request received for email: {}", request.getEmailId());
        AuthResponse authResponse = authService.register(request);
        logger.info("Registration successful for email: {}", request.getEmailId());

        GenericResponse<AuthResponse> genericResponse = new GenericResponse<>("User registered successfully", authResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(genericResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<GenericResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        logger.info("Login request received for email: {}", request.getEmailId());
        AuthResponse authResponse = authService.login(request);
        logger.info("Login successful for email: {}", request.getEmailId());

        GenericResponse<AuthResponse> genericResponse = new GenericResponse<>("Login successful", authResponse);

        return ResponseEntity.ok(genericResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<GenericResponse<String>> logout(@RequestBody RefreshToken refreshToken) {
        logger.info("Logout request received");
        String message = authService.logout(refreshToken);
        logger.info("Logout successful");

        GenericResponse<String> genericResponse = new GenericResponse<>(message, null);

        return ResponseEntity.ok(genericResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<GenericResponse<AuthResponse>> refresh(@RequestBody RefreshToken refreshToken) {
        logger.info("Token refresh request received");
        AuthResponse authResponse = authService.refresh(refreshToken);
        logger.info("Token refresh successful");

        GenericResponse<AuthResponse> genericResponse = new GenericResponse<>("Token refreshed successfully", authResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(genericResponse);
    }

    @DeleteMapping("/deleteUser")
    public ResponseEntity<GenericResponse<String>> deleteUser(@RequestBody Map<String, UUID> userId) {
        UUID id = userId.get("userId");
        logger.info("Delete user request received for userId: {}", id);
        String message = authService.deleteUser(id);
        logger.info("User deletion completed for userId: {}", id);

        GenericResponse<String> genericResponse = new GenericResponse<>(message, null);

        return ResponseEntity.ok(genericResponse);
    }
}
