package com.vishal.queryTrack.services.impl;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.services.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;

@Service
public class JwtServiceImpl implements JwtService {

    @Value("${jwt.private-key-pem}")
    private String privateKeyPem;

    @Value("${jwt.issuer}")
    private String issuer;

    private static final long ACCESS_TOKEN_EXPIRATION = 1000L * 60 * 120;
    private static final long REFRESH_TOKEN_EXPIRATION = 1000L * 60 * 60 * 24 * 7;

    private PrivateKey privateKey;
    private RSAPublicKey publicKey;

    @PostConstruct
    public void init() {
        try {
            String normalizedPem = privateKeyPem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(normalizedPem.getBytes(StandardCharsets.UTF_8));
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            this.privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(keyBytes));

            RSAPrivateCrtKey privateCrtKey = (RSAPrivateCrtKey) this.privateKey;
            this.publicKey = (RSAPublicKey) keyFactory.generatePublic(
                    new RSAPublicKeySpec(privateCrtKey.getModulus(), privateCrtKey.getPublicExponent()));
        } catch (Exception ex) {
            throw new IllegalArgumentException("JWT private key not initialized properly", ex);
        }
    }

    @Override
    public RSAPublicKey getPublicKey() {
        return publicKey;
    }

    private String generateToken(String emailId, UUID userId, String role, String username, long expirationTime) {
        return Jwts.builder()
                .subject(emailId)
                .issuer(issuer)
                .claim("userId", userId.toString())
                .claim("role", role)
                .claim("username", username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    @Override
    public String generateAccessToken(String emailId, UUID userId, String role, String username) {
        return generateToken(emailId, userId, role, username, ACCESS_TOKEN_EXPIRATION);
    }

    @Override
    public String generateRefreshToken(String emailId, UUID userId, String role, String username) {
        return generateToken(emailId, userId, role, username, REFRESH_TOKEN_EXPIRATION);
    }

    @Override
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        Claims claims = extractClaims(token);
        return claimResolver.apply(claims);
    }

    @Override
    public String extractEmailId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    @Override
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    @Override
    public String extractIssuer(String token) {
        return extractClaim(token, Claims::getIssuer);
    }

    @Override
    public boolean isTokenValid(String token) {
        try {
            return new Date().before(extractExpiration(token)) && issuer.equals(extractIssuer(token));
        } catch (Exception ex) {
            return false;
        }
    }
}
