package com.vishal.queryTrack.services;

import com.vishal.queryTrack.services.impl.JwtServiceImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class JwtServiceTests {

    @InjectMocks
    private JwtServiceImpl jwtService;

    private final String TEST_SECRET = "thisisatestsecretkeyforjwttokengeneration"; // Must be at least 32 bytes
    private final String TEST_ISSUER = "queryTrack-test";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(jwtService, "SECRET", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "ISSUER", TEST_ISSUER);
        jwtService.init(); // Manually call init to set up the secret key
    }

    @Test
    void generateAccessToken_shouldReturnValidToken() {
        UUID userId = UUID.randomUUID();
        String email = "test@example.com";
        String role = "USER";

        String token = jwtService.generateAccessToken(email, userId, role);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        Claims claims = jwtService.extractClaims(token);
        assertEquals(email, claims.getSubject());
        assertEquals(userId.toString(), claims.get("userId", String.class));
        assertEquals(role, claims.get("role", String.class));
        assertEquals(TEST_ISSUER, claims.getIssuer());
        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    void generateRefreshToken_shouldReturnValidToken() {
        UUID userId = UUID.randomUUID();
        String email = "test@example.com";
        String role = "USER";

        String token = jwtService.generateRefreshToken(email, userId, role);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        Claims claims = jwtService.extractClaims(token);
        assertEquals(email, claims.getSubject());
        assertEquals(userId.toString(), claims.get("userId", String.class));
        assertEquals(role, claims.get("role", String.class));
        assertEquals(TEST_ISSUER, claims.getIssuer());
        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    void extractEmailId_shouldReturnCorrectEmail() {
        UUID userId = UUID.randomUUID();
        String email = "test@example.com";
        String role = "USER";
        String token = jwtService.generateAccessToken(email, userId, role);

        String extractedEmail = jwtService.extractEmailId(token);
        assertEquals(email, extractedEmail);
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        UUID userId = UUID.randomUUID();
        String email = "test@example.com";
        String role = "USER";
        String token = jwtService.generateAccessToken(email, userId, role);

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {
        SecretKey key = (SecretKey) ReflectionTestUtils.getField(jwtService, "secretKey");
        String expiredToken = Jwts.builder()
                .claims()
                .subject("test@example.com")
                .issuer(TEST_ISSUER)
                .issuedAt(new Date(System.currentTimeMillis() - 2000)) // Issued 2 seconds ago
                .expiration(new Date(System.currentTimeMillis() - 1000)) // Expired 1 second ago
                .and()
                .signWith(key)
                .compact();

        assertFalse(jwtService.isTokenValid(expiredToken));
    }

    @Test
    void isTokenValid_shouldReturnFalseForInvalidIssuer() {
        String invalidIssuer = "invalid-issuer";
        String originalIssuer = ReflectionTestUtils.getField(jwtService, "ISSUER").toString();
        ReflectionTestUtils.setField(jwtService, "ISSUER", invalidIssuer);
        jwtService.init();

        UUID userId = UUID.randomUUID();
        String email = "test@example.com";
        String role = "USER";
        String token = jwtService.generateAccessToken(email, userId, role);

        // Temporarily set back to original issuer for validation to fail
        ReflectionTestUtils.setField(jwtService, "ISSUER", originalIssuer);
        jwtService.init();

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void init_shouldThrowExceptionIfSecretTooShort() {
        ReflectionTestUtils.setField(jwtService, "SECRET", "short");
        assertThrows(IllegalArgumentException.class, () -> jwtService.init());
    }
}
