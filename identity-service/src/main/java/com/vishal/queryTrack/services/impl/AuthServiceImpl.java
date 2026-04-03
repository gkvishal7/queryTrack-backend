package com.vishal.queryTrack.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RefreshRequest;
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

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepo userRepo, JwtService jwtService, AuthenticationManager authenticationManager,
            RefreshTokenService refreshTokenService, PasswordEncoder passwordEncoder) {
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
            throw new AuthException.UserAlreadyExistsException("User with this email already exists");
        }
        if (userRepo.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new AuthException.UserAlreadyExistsException("User with this phone number already exists");
        }

        User user = UserMapper.toUser(request, passwordEncoder);
        userRepo.save(user);

        String accessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId(), user.getRole().name(), user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId(), user.getRole().name(), user.getUsername());
        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);
        return UserMapper.toAuthResponse(user, accessToken, savedRefreshToken.getToken());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmailId(), request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepo.findByEmailId(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        String accessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId(), user.getRole().name(), user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getEmailId(), user.getId(), user.getRole().name(), user.getUsername());
        RefreshToken savedRefreshToken = refreshTokenService.createRefreshToken(user, refreshToken);

        return UserMapper.toAuthResponse(user, accessToken, savedRefreshToken.getToken());
    }

    @Override
    public String logout(String refreshToken) {
        refreshTokenService.deleteRefreshToken(refreshToken);
        return "Logout successful";
    }

    @Override
    public AuthResponse refresh(RefreshRequest refreshToken) {
        RefreshToken existingRefreshToken = refreshTokenService.fetchRefreshToken(refreshToken.getRefreshToken());
        if (!refreshTokenService.isValidRefreshToken(existingRefreshToken.getToken())) {
            throw new AuthException.InvalidRefreshTokenException("Invalid refresh token");
        }

        User user = existingRefreshToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user.getEmailId(), user.getId(), user.getRole().name(), user.getUsername());
        return UserMapper.toAuthResponse(user, newAccessToken, existingRefreshToken.getToken());
    }
}
