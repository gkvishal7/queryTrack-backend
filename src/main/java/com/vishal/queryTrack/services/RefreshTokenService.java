package com.vishal.queryTrack.services;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.repo.RefreshTokenRepo;

@Service
public class RefreshTokenService 
{
    private final RefreshTokenRepo tokenRepo;

    public RefreshTokenService(RefreshTokenRepo tokenRepo) 
    {
        this.tokenRepo = tokenRepo;
    }

    public RefreshToken createRefreshToken(User user, String refreshToken) 
    {
        Optional<RefreshToken> existingToken = tokenRepo.findByUser(user);

        if(existingToken.isPresent()){
            RefreshToken token = existingToken.get();
            token.setToken(refreshToken);
            token.setExpiryDate(Instant.now().plusSeconds(7 * 24 * 60 * 60));
            return tokenRepo.save(token);

        }else{
            RefreshToken token = new RefreshToken();
            token.setUser(user);
            token.setToken(refreshToken);
            token.setExpiryDate(Instant.now().plusSeconds(7 * 24 * 60 * 60));

            return tokenRepo.save(token);
        }
    }

    public RefreshToken fetchRefreshToken(String token) 
    {
        return tokenRepo.findByToken(token).orElseThrow(() -> new RuntimeException("Refresh token not found"));
    }

    public boolean isValidRefreshToken(String token) 
    {
        RefreshToken refreshToken = tokenRepo.findByToken(token).orElse(null);
        if(refreshToken == null)
            return false;

        return refreshToken.getExpiryDate().isAfter(Instant.now());        
    }

    public void deleteRefreshToken(String refreshToken) {
        Optional<RefreshToken> token = tokenRepo.findByToken(refreshToken.substring(1, refreshToken.length()-1));
        if(token.isEmpty())
            throw new RuntimeException("Refresh token not found");
        else{
            tokenRepo.delete(token.get());
        }
    
    }
}
