package com.vishal.queryTrack.services;

import java.util.Date;
import java.util.UUID;

import io.jsonwebtoken.Claims;

public interface JwtService {
    String generateAccessToken(String emailId, UUID userId);
    String generateRefreshToken(String emailId, UUID userId);
    Claims extractClaims(String token);
    String extractEmailId(String token);
    Date extractExpiration(String token);
    String extractIssuer(String token);
    boolean isTokenValid(String token);
}