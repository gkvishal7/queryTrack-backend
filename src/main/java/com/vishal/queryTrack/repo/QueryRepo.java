package com.vishal.queryTrack.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;

public interface QueryRepo extends JpaRepository<Query, Long>  {
    List<Query> findByUser(User user);
}
