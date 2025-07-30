package com.vishal.queryTrack.services;

import com.vishal.queryTrack.exceptions.AuthException.InvalidRefreshTokenException;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.repo.RefreshTokenRepo;
import com.vishal.queryTrack.services.impl.RefreshTokenServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTests {

    @Mock
    private RefreshTokenRepo tokenRepo;

    @InjectMocks
    private RefreshTokenServiceImpl refreshTokenService;

    private User user;
    private RefreshToken refreshToken;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmailId("test@example.com");

        refreshToken = new RefreshToken();
        refreshToken.setToken("testRefreshToken");
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600)); // 1 hour from now
    }

    @Test
    void createRefreshToken_shouldCreateNewTokenIfNoneExists() {
        when(tokenRepo.findByUser(user)).thenReturn(Optional.empty());
        when(tokenRepo.save(any(RefreshToken.class))).thenAnswer(invocation -> {
            RefreshToken savedToken = invocation.getArgument(0);
            savedToken.setToken("newTestToken"); // Set the token explicitly
            return savedToken;
        });

        RefreshToken result = refreshTokenService.createRefreshToken(user, "newTestToken");

        assertNotNull(result);
        assertEquals("newTestToken", result.getToken());
        verify(tokenRepo, times(1)).findByUser(user);
        verify(tokenRepo, times(1)).save(any(RefreshToken.class));
    }

    @Test
    void createRefreshToken_shouldUpdateExistingToken() {
        when(tokenRepo.findByUser(user)).thenReturn(Optional.of(refreshToken));
        when(tokenRepo.save(any(RefreshToken.class))).thenReturn(refreshToken);

        RefreshToken result = refreshTokenService.createRefreshToken(user, "updatedTestToken");

        assertNotNull(result);
        assertEquals("updatedTestToken", result.getToken());
        verify(tokenRepo, times(1)).findByUser(user);
        verify(tokenRepo, times(1)).save(any(RefreshToken.class));
    }

    @Test
    void fetchRefreshToken_shouldReturnToken_whenFound() {
        when(tokenRepo.findByToken("testRefreshToken")).thenReturn(Optional.of(refreshToken));

        RefreshToken result = refreshTokenService.fetchRefreshToken("testRefreshToken");

        assertNotNull(result);
        assertEquals("testRefreshToken", result.getToken());
        verify(tokenRepo, times(1)).findByToken("testRefreshToken");
    }

    @Test
    void fetchRefreshToken_shouldThrowException_whenNotFound() {
        when(tokenRepo.findByToken(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.fetchRefreshToken("nonExistentToken"));
        verify(tokenRepo, times(1)).findByToken("nonExistentToken");
    }

    @Test
    void isValidRefreshToken_shouldReturnTrue_forValidToken() {
        when(tokenRepo.findByToken("testRefreshToken")).thenReturn(Optional.of(refreshToken));

        assertTrue(refreshTokenService.isValidRefreshToken("testRefreshToken"));
    }

    @Test
    void isValidRefreshToken_shouldReturnFalse_forExpiredToken() {
        refreshToken.setExpiryDate(Instant.now().minusSeconds(1)); // Expired
        when(tokenRepo.findByToken("testRefreshToken")).thenReturn(Optional.of(refreshToken));

        assertFalse(refreshTokenService.isValidRefreshToken("testRefreshToken"));
    }

    @Test
    void deleteRefreshToken_shouldDeleteToken() {
        when(tokenRepo.findByToken("testRefreshToken")).thenReturn(Optional.of(refreshToken));
        doNothing().when(tokenRepo).delete(refreshToken);

        refreshTokenService.deleteRefreshToken("testRefreshToken");

        verify(tokenRepo, times(1)).delete(refreshToken);
    }

    @Test
    void deleteRefreshToken_shouldThrowException_whenTokenNotFound() {
        when(tokenRepo.findByToken("nonExistentToken")).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.deleteRefreshToken("nonExistentToken"));
        verify(tokenRepo, never()).delete(any(RefreshToken.class));
    }
}
