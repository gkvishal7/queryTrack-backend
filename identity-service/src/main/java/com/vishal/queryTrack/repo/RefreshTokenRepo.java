package com.vishal.queryTrack.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vishal.queryTrack.models.RefreshToken;
import com.vishal.queryTrack.models.User;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, UUID>
{
    Optional<RefreshToken> findByUser(User user);
    Optional<RefreshToken> findByToken(String token);

    @Modifying
    @Query("delete from RefreshToken rt where rt.user.id = :userId")
    void deleteByUserId(@Param("userId") UUID userId);
}
