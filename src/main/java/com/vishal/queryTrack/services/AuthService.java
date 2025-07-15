package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.LoginRequest;
import com.vishal.queryTrack.dto.RegisterRequest;
import com.vishal.queryTrack.models.RefreshToken;

public interface AuthService {
    GenericResponse<?> register(RegisterRequest request);
    GenericResponse<?> login(LoginRequest request);
    GenericResponse<?> logout(RefreshToken refreshToken);
    GenericResponse<?> refresh(RefreshToken refreshToken);
    String deleteUser(Long id);
}