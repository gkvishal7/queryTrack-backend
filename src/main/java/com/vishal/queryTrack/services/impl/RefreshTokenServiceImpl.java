package com.vishal.queryTrack.services.impl;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.vishal.queryTrack.exceptions.AuthException.InvalidRefreshTokenException;
import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.repo.RefreshTokenRepo;
import com.vishal.queryTrack.services.RefreshTokenService;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService 
{
    private final RefreshTokenRepo tokenRepo;

    public RefreshTokenServiceImpl(RefreshTokenRepo tokenRepo) 
    {
        this.tokenRepo = tokenRepo;
    }

    public RefreshToken createRefreshToken(User user, String refreshToken) 
    {
        Optional<RefreshToken> existingToken = tokenRepo.findByUser(user);

        RefreshToken token;
        if(existingToken.isPresent()){
            token = existingToken.get();

        }else{
            token = new RefreshToken();
            token.setUser(user);

        }
        token.setToken(refreshToken);
        token.setExpiryDate(Instant.now().plusSeconds(7 * 24 * 60 * 60));
        return tokenRepo.save(token);
    }

    public RefreshToken fetchRefreshToken(String token) 
    {
        return tokenRepo.findByToken(token).orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not found"));
    }

    public boolean isValidRefreshToken(String token) 
    {
        RefreshToken refreshToken = tokenRepo.findByToken(token).orElse(null);
        if(refreshToken == null)
            return false;

        return refreshToken.getExpiryDate().isAfter(Instant.now());        
    }

    public void deleteRefreshToken(String refreshToken) {
        Optional<RefreshToken> token = tokenRepo.findByToken(refreshToken);
        if(token.isEmpty())
            throw new InvalidRefreshTokenException("Refresh token not found");
        else{
            tokenRepo.delete(token.get());
        }
    }
}