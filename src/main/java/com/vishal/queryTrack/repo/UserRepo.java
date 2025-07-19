package com.vishal.queryTrack.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.User;

public interface UserRepo extends JpaRepository<User, UUID> {
    Optional<User> findByEmailId(String emailId);
    Optional<User> findByPhoneNumber(String phoneNumber);
}
