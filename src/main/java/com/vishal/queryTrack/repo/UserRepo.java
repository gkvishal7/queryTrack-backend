package com.vishal.queryTrack.repo;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;

public interface UserRepo extends JpaRepository<User, UUID> {
    Optional<User> findByEmailId(String emailId);
    Optional<User> findByPhoneNumber(String phoneNumber);
    Page<User> findByRole(UserRole role, Pageable pageable);
}
