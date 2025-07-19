package com.vishal.queryTrack.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, UUID>
{
    Optional<RefreshToken> findByUser(User user);
    Optional<RefreshToken> findByToken(String token);
}
