package com.vishal.queryTrack.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.vishal.queryTrack.models.RefreshToken;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Long>
{
    Optional<RefreshToken> findByToken(String token);
}
