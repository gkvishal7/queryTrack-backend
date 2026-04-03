package com.vishal.queryTrack.services;

import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user, String refreshToken);
    RefreshToken fetchRefreshToken(String token);
    boolean isValidRefreshToken(String token);
    void deleteRefreshToken(String refreshToken);
}