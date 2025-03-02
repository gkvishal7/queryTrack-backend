package com.vishal.queryTrack.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.Query;

public interface QueryRepo extends JpaRepository<Query, Long>  {
    
}
