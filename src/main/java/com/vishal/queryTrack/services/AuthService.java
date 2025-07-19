package com.vishal.queryTrack.services;

import java.util.UUID;

import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;
import com.vishal.queryTrack.models.RefreshToken;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    String logout(RefreshToken refreshToken);
    AuthResponse refresh(RefreshToken refreshToken);
    String deleteUser(UUID id);
}