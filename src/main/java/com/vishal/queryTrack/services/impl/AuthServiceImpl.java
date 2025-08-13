package com.vishal.queryTrack.services.impl;

import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.mapper.UserMapper;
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

import java.util.UUID;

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
    public AuthResponse register(RegisterRequest request) {
        logger.info("Attempting to register user with email: {}", request.getEmailId());
        if (userRepo.findByEmailId(request.getEmailId()).isPresent()) {
            logger.warn("Registration failed: Email {} already exists", request.getEmailId());
            throw new AuthException.UserAlreadyExistsException("User with this email already exists");
        }

        if (userRepo.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            logger.warn("Registration failed: Phone Number {} already exists", request.getPhoneNumber());
            throw new AuthException.UserAlreadyExistsException("User with this phone number already exists");
        }

        User user = UserMapper.toUser(request, passwordEncoder);
        userRepo.save(user);
        logger.info("User registered successfully with email: {}", request.getEmailId());

        String accessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId(), user.getRole().name());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        return UserMapper.toAuthResponse(user, accessToken, savedRefreshToken.getToken());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        logger.info("Processing login for email: {}", request.getEmailId());
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepo.findByEmailId(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found after authentication"));

        String accessToken = jwtService.generateAccessToken(userDetails.getUsername(), user.getId(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(userDetails.getUsername(), user.getId(), user.getRole().name());

        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        return UserMapper.toAuthResponse(user, accessToken, savedRefreshToken.getToken());
    }

    @Override
    public String logout(RefreshToken refreshToken) {
        logger.info("Processing logout for refresh token: {}", refreshToken.getToken());
        refreshTokenService.deleteRefreshToken(refreshToken.getToken());
        logger.info("Logout successful for refresh token: {}", refreshToken.getToken());
        return "Logout successful";
    }

    @Override
    public AuthResponse refresh(RefreshToken refreshToken) {
        logger.info("Processing token refresh for refresh token: {}", refreshToken.getToken());
        RefreshToken existingRefreshToken = refreshTokenService.fetchRefreshToken(refreshToken.getToken());

        if (!refreshTokenService.isValidRefreshToken(existingRefreshToken.getToken())) {
            logger.warn("Token refresh failed: Invalid refresh token");
            throw new AuthException.InvalidRefreshTokenException("Invalid refresh token");
        }

        User user = existingRefreshToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId(), user.getRole().name());
        String newRefreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId(), user.getRole().name());

        refreshTokenService.deleteRefreshToken(existingRefreshToken.getToken());
        refreshTokenService.createRefreshToken(user, newRefreshToken);

        return UserMapper.toAuthResponse(user, newAccessToken, newRefreshToken);
    }

    @Override
    public String deleteUser(UUID id) {
        logger.info("Processing delete user for ID: {}", id);
        User user = userRepo.findById(id).orElseThrow(() -> new AuthException.UserNotFoundException("User not found"));
        userRepo.delete(user);
        logger.info("User deleted successfully for ID: {}", id);
        return "User deleted successfully";
    }
}
