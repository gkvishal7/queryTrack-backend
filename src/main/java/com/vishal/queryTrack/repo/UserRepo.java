package com.vishal.queryTrack.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.User;

public interface UserRepo extends JpaRepository<User, Long> {
    
}
