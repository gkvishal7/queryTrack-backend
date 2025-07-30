package com.vishal.queryTrack.services.impl;

import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import com.vishal.queryTrack.services.JwtService;

@Service
public class JwtServiceImpl implements JwtService {
    
    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.issuer}")
    private String ISSUER;

    private final long ACCESS_TOKEN_EXPIRATION = 1000 * 60 * 120;
    private final long REFRESH_TOKEN_EXPIRATION = 1000 * 60 * 60 * 24 * 7;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        if (SECRET == null || SECRET.length() < 32) {
            throw new IllegalArgumentException("JWT secret key not Initialized properly");
        }
        this.secretKey = Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    private String generateToken(String emailId, UUID userId, String role, long expirationTime)
    {
        return Jwts.builder()
                .claims()
                .subject(emailId)
                .add("userId", userId)
                .add("role", role)
                .issuer(ISSUER)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .and()
                .signWith(secretKey)
                .compact();
    }
    
    public String generateAccessToken(String emailId, UUID userId, String role)
    {
        return generateToken(emailId, userId, role, ACCESS_TOKEN_EXPIRATION);
    }

    public String generateRefreshToken(String emailId, UUID userId, String role)
    {
        return generateToken(emailId, userId, role, REFRESH_TOKEN_EXPIRATION);
    }

    public Claims extractClaims(String token)
    {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver)
    {
        final Claims claims = extractClaims(token);
        return claimResolver.apply(claims);
    }

    public String extractEmailId(String token)
    {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token)
    {
        return extractClaim(token, Claims::getExpiration);
    }

    public String extractIssuer(String token)
    {
        return extractClaim(token, Claims::getIssuer);
    }

    public boolean isTokenValid(String token)
    {
        try {
            return new Date().before(extractExpiration(token))
                    && extractIssuer(token).equals(ISSUER);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return false;
        }
    }

}
