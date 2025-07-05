package com.vishal.queryTrack.controllers;

import java.util.Map;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.models.RefreshToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.services.AuthService;

@RestController
@RequestMapping("/api/public")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private AuthService authService;

    public AuthController(AuthService service)
    {
        this.authService = service;
    }
    
    @PostMapping("/register")
    public ResponseEntity<GenericResponse<?>> register(@RequestBody RegisterRequest request)
    {
        logger.info("Register request received for email: {}", request.getEmailId());
        GenericResponse<?> response = authService.register(request);
        logger.info("Registration successful for email: {}", request.getEmailId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<GenericResponse<?>> login(@RequestBody LoginRequest request)
    {
        logger.info("Login request received for email: {}", request.getEmailId());
        GenericResponse<?> response = authService.login(request);
        logger.info("Login successful for email: {}", request.getEmailId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<GenericResponse<?>> logout(@RequestBody RefreshToken refreshToken)
    {
        logger.info("Logout request received");
        if(refreshToken.getToken() == null || refreshToken.getToken().isEmpty())
        {
            logger.warn("Logout failed: Refresh token is required");
            throw new AuthException.InvalidRefreshTokenException("Refresh token is required");
        }

        GenericResponse<?> response = authService.logout(refreshToken);
        logger.info("Logout successful");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/refresh")
    public ResponseEntity<GenericResponse<?>> refresh(@RequestBody RefreshToken refreshToken)
    {
        logger.info("Token refresh request received");
        GenericResponse<?> response = authService.refresh(refreshToken);

        if (response.getMessage() != null && response.getData() == null) {
            logger.warn("Token refresh failed: Invalid refresh token");
            throw new AuthException.InvalidRefreshTokenException("Invalid refresh token");
        }
        logger.info("Token refresh successful");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/deleteUser")
    public ResponseEntity<String> deleteUser(@RequestBody Map<String, Long> userId)
    {
        Long id = userId.get("userId");
        logger.info("Delete user request received for userId: {}", id);
        String response = authService.deleteUser(id);
        logger.info("User deletion completed for userId: {}", id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
