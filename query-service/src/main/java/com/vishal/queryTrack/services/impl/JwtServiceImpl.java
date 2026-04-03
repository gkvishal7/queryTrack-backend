package com.vishal.queryTrack.services.impl;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;

@Service
public class JwtServiceImpl implements JwtService {

    @Value("${jwt.public-key-pem}")
    private String publicKeyPem;

    @Value("${jwt.issuer}")
    private String issuer;

    private RSAPublicKey publicKey;

    @PostConstruct
    public void init() {
        try {
            String normalizedPem = publicKeyPem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(normalizedPem.getBytes(StandardCharsets.UTF_8));
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            this.publicKey = (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(keyBytes));
        } catch (Exception ex) {
            throw new IllegalArgumentException("JWT public key not initialized properly", ex);
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
    }

    @Override
    public UserPrincipal parseToken(String token) {
        Claims claims = parseClaims(token);
        return new UserPrincipal(
                UUID.fromString(claims.get("userId", String.class)),
                claims.getSubject(),
                claims.get("username", String.class),
                UserRole.valueOf(claims.get("role", String.class)));
    }

    @Override
    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseClaims(token);
            return issuer.equals(claims.getIssuer()) && new Date().before(claims.getExpiration());
        } catch (Exception ex) {
            return false;
        }
    }
}
