package com.vishal.queryTrack.repo;

import java.util.Collection;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.enums.QueryStatus;

public interface QueryRepo extends JpaRepository<Query, UUID> {
    Page<Query> findByCreatedBy(UUID createdBy, Pageable pageable);
    long countByCreatedBy(UUID createdBy);
    long countByCategory(Category category);
    long countByStatus(QueryStatus status);
    long countByStatusAndCreatedBy(QueryStatus status, UUID createdBy);
    long deleteByCreatedBy(UUID createdBy);
    java.util.List<Query> findByCreatedByIn(Collection<UUID> createdBy);
}
