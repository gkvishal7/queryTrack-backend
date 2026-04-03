package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.LoginRequest;
import com.vishal.queryTrack.dto.request.RefreshRequest;
import com.vishal.queryTrack.dto.request.RegisterRequest;
import com.vishal.queryTrack.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    String logout(String refreshToken);
    AuthResponse refresh(RefreshRequest refreshToken);
}
