package com.vishal.queryTrack.services.impl;

import java.time.Instant;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.vishal.queryTrack.exceptions.AuthException.InvalidRefreshTokenException;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.repo.RefreshTokenRepo;
import com.vishal.queryTrack.services.RefreshTokenService;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService 
{
    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenServiceImpl.class);
    private final RefreshTokenRepo tokenRepo;

    public RefreshTokenServiceImpl(RefreshTokenRepo tokenRepo) 
    {
        this.tokenRepo = tokenRepo;
    }

    public RefreshToken createRefreshToken(User user, String refreshToken) 
    {
        logger.info("Attempting to create or update refresh token for user: {}", user.getEmailId());
        Optional<RefreshToken> existingToken = tokenRepo.findByUser(user);

        RefreshToken token;
        if(existingToken.isPresent()){
            token = existingToken.get();
            logger.debug("Existing refresh token found for user: {}", user.getEmailId());
        }else{
            token = new RefreshToken();
            token.setUser(user);
            logger.debug("No existing refresh token found, creating new one for user: {}", user.getEmailId());
        }
        token.setToken(refreshToken);
        token.setExpiryDate(Instant.now().plusSeconds(7 * 24 * 60 * 60));
        RefreshToken savedToken = tokenRepo.save(token);
        logger.info("Refresh token created/updated successfully for user: {}", user.getEmailId());
        return savedToken;
    }

    public RefreshToken fetchRefreshToken(String token) 
    {
        logger.info("Attempting to fetch refresh token: {}", token);
        return tokenRepo.findByToken(token).orElseThrow(() -> {
            logger.warn("Refresh token not found: {}", token);
            return new InvalidRefreshTokenException("Refresh token not found");
        });
    }

    public boolean isValidRefreshToken(String token) 
    {
        logger.info("Checking validity of refresh token: {}", token);
        RefreshToken refreshToken = tokenRepo.findByToken(token).orElse(null);
        if(refreshToken == null) {
            logger.warn("Refresh token is null or not found: {}", token);
            return false;
        }

        boolean isValid = refreshToken.getExpiryDate().isAfter(Instant.now());
        if (!isValid) {
            logger.warn("Refresh token {} is expired.", token);
        } else {
            logger.info("Refresh token {} is valid.", token);
        }
        return isValid;        
    }

    public void deleteRefreshToken(String refreshToken) {
        logger.info("Attempting to delete refresh token: {}", refreshToken);
        Optional<RefreshToken> token = tokenRepo.findByToken(refreshToken);
        if(token.isEmpty()) {
            logger.warn("Refresh token not found for deletion: {}", refreshToken);
            throw new InvalidRefreshTokenException("Refresh token not found");
        } else {
            tokenRepo.delete(token.get());
            logger.info("Refresh token {} deleted successfully.", refreshToken);
        }
    }
}