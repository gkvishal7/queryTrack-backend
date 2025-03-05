package com.vishal.queryTrack.services;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.issuer}")
    private String ISSUER;

    private final long EXPIRATION_TIME = 1000 * 60 * 120;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        if (SECRET == null || SECRET.length() < 32) {
            throw new IllegalArgumentException("JWT secret key not Initialized properly");
        }
        this.secretKey = Keys.hmacShaKeyFor(SECRET.getBytes());
    }
    

    public String generateToken(String emailId)
    {
        return Jwts.builder()
                .claims()
                .subject(emailId)
                .issuer(ISSUER)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .and()
                .signWith(secretKey)
                .compact();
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
        return new Date().before(extractExpiration(token))
                && extractIssuer(token).equals(ISSUER);
    }

}
