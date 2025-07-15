package com.vishal.queryTrack.services.impl;

import com.vishal.queryTrack.dto.AuthResponse;
import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.AuthService;
import com.vishal.queryTrack.services.JwtService;
import com.vishal.queryTrack.services.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepo userRepo, JwtService jwtService, AuthenticationManager authenticationManager, RefreshTokenService refreshTokenService, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public GenericResponse<?> register(RegisterRequest request) {
        logger.info("Attempting to register user with email: {}", request.getEmailId());
        if (userRepo.findByEmailId(request.getEmailId()).isPresent()) {
            logger.warn("Registration failed: Email {} already exists", request.getEmailId());
            throw new AuthException.UserAlreadyExistsException("User with this email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .emailId(request.getEmailId())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .department(request.getDepartment())
                .role(request.getRole())
                .build();

        userRepo.save(user);
        logger.info("User registered successfully with email: {}", request.getEmailId());

        String accessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(savedRefreshToken.getToken())
                .emailId(user.getEmailId())
                .username(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();

        return GenericResponse.builder()
                .data(response)
                .message("User registered successfully")
                .build();
    }

    @Override
    public GenericResponse<?> login(LoginRequest request) {
        logger.info("Processing login for email: {}", request.getEmailId());
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepo.findByEmailId(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found after authentication"));

        String accessToken = jwtService.generateAccessToken(userDetails.getUsername(), user.getId());
        String refreshToken = jwtService.generateRefreshToken(userDetails.getUsername(), user.getId());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(savedRefreshToken.getToken())
                .emailId(user.getEmailId())
                .username(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();

        logger.info("Login successful for user: {} with role: {}", user.getEmailId(), user.getRole());
        return GenericResponse.builder()
                .data(response)
                .build();
    }

    @Override
    public GenericResponse<?> logout(RefreshToken refreshToken) {
        logger.info("Processing logout for refresh token: {}", refreshToken.getToken());
        refreshTokenService.deleteRefreshToken(refreshToken.getToken());
        logger.info("Logout successful for refresh token: {}", refreshToken.getToken());
        return GenericResponse.builder()
                .message("Logout successful")
                .build();
    }

    @Override
    public GenericResponse<?> refresh(RefreshToken refreshToken) {
        logger.info("Processing token refresh for refresh token: {}", refreshToken.getToken());
        RefreshToken existingRefreshToken = refreshTokenService.fetchRefreshToken(refreshToken.getToken());

        if (!refreshTokenService.isValidRefreshToken(existingRefreshToken.getToken())) {
            logger.warn("Token refresh failed: Invalid refresh token");
            throw new AuthException.InvalidRefreshTokenException("Invalid refresh token");
        }

        User user = existingRefreshToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId());
        String newRefreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId());

        refreshTokenService.deleteRefreshToken(existingRefreshToken.getToken());
        refreshTokenService.createRefreshToken(user, newRefreshToken);

        AuthResponse response = AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .emailId(user.getEmailId())
                .username(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();

        logger.info("Token refresh successful for user: {}", user.getEmailId());
        return GenericResponse.builder()
                .data(response)
                .build();
    }

    @Override
    public String deleteUser(Long id) {
        logger.info("Processing delete user for ID: {}", id);
        User user = userRepo.findById(id).orElseThrow(() -> new AuthException.UserNotFoundException("User not found"));
        userRepo.delete(user);
        logger.info("User deleted successfully for ID: {}", id);
        return "User deleted successfully";
    }
}
