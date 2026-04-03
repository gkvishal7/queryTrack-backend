package com.vishal.queryTrack.services;

import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.UUID;

import io.jsonwebtoken.Claims;

public interface JwtService {
    String generateAccessToken(String emailId, UUID userId, String role, String username);
    String generateRefreshToken(String emailId, UUID userId, String role, String username);
    Claims extractClaims(String token);
    String extractEmailId(String token);
    Date extractExpiration(String token);
    String extractIssuer(String token);
    boolean isTokenValid(String token);
    RSAPublicKey getPublicKey();
}
