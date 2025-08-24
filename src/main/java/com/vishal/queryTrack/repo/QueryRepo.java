package com.vishal.queryTrack.repo;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.QueryStatus;

public interface QueryRepo extends JpaRepository<Query, UUID>  {
    Page<Query> findByUser(User user, Pageable pageable);
    long countByUser(User user);
    long countByCategory(Category category);
    Page<Query> findAll(Pageable pageable);
    long countByStatus(QueryStatus status);
    long countByStatusAndUser(QueryStatus status, User user);
}
