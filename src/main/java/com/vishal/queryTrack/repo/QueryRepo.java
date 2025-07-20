package com.vishal.queryTrack.repo;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;

public interface QueryRepo extends JpaRepository<Query, UUID>  {
    List<Query> findByUser(User user);
    long countByUser(User user);
}
