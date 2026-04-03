package com.vishal.queryTrack.services.impl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.dto.response.QuerySummary;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.mapper.CategoryMapper;
import com.vishal.queryTrack.mapper.QueryMapper;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.QueryService;

@Service
public class QueryServiceImpl implements QueryService {

    private static final Logger logger = LoggerFactory.getLogger(QueryServiceImpl.class);
    private final QueryRepo queryRepo;
    private final CategoryRepo categoryRepo;
    private final Clock clock;

    public QueryServiceImpl(QueryRepo queryRepo, CategoryRepo categoryRepo, Clock clock) {
        this.queryRepo = queryRepo;
        this.categoryRepo = categoryRepo;
        this.clock = clock;
    }

    @Override
    public QuerySummaryResponse getQueries(int page, int size, UserPrincipal currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryIssueDate"));
        UUID userId = currentUser.getId();

        long openQueries = queryRepo.countByStatusAndCreatedBy(QueryStatus.OPEN, userId);
        long inProgressQueries = queryRepo.countByStatusAndCreatedBy(QueryStatus.IN_PROGRESS, userId);
        long resolvedQueries = queryRepo.countByStatusAndCreatedBy(QueryStatus.RESOLVED, userId);

        Page<Query> queryPage = queryRepo.findByCreatedBy(userId, pageable);
        List<QuerySummary> queries = queryPage.getContent().stream().map(QueryMapper::toQuerySummary).toList();
        return QueryMapper.toQuerySummaryResponse(queries, new QueryStats(openQueries, inProgressQueries, resolvedQueries));
    }

    @Override
    public List<CategoryResponse> getCategories() {
        return categoryRepo.findAll(Sort.by(Sort.Direction.ASC, "name")).stream().map(CategoryMapper::toCategoryResponse).toList();
    }

    @Override
    public QueryResponse getQueryById(UUID queryId, UserPrincipal currentUser) {
        Query query = queryRepo.findById(queryId).orElseThrow(() -> new IllegalArgumentException("Query not found"));
        if (!canAccess(query, currentUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to view this query");
        }
        return QueryMapper.toQueryResponse(query);
    }

    @Override
    public QueryResponse addQuery(QueryRequest request, UserPrincipal currentUser) {
        Category category = categoryRepo.findByName(request.getCategoryName())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        LocalDateTime now = LocalDateTime.now(clock);
        Query savedQuery = queryRepo.save(QueryMapper.toQuery(request, currentUser, category, now));
        logger.info("Created query {} for user {}", savedQuery.getId(), currentUser.getId());
        return QueryMapper.toQueryResponse(savedQuery);
    }

    @Override
    public QueryResponse updateQuery(QueryRequest request, UUID queryId, UserPrincipal currentUser) {
        Query query = queryRepo.findById(queryId).orElseThrow(() -> new IllegalArgumentException("Query not found"));
        if (!canAccess(query, currentUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this query");
        }
        Category category = categoryRepo.findByName(request.getCategoryName())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        query.setTitle(request.getTitle());
        query.setDescription(request.getDescription());
        query.setCategory(category);
        query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        if (request.getStatus() != null) {
            query.setStatus(QueryStatus.valueOf(request.getStatus().toUpperCase()));
        }
        query.setUpdatedAt(LocalDateTime.now(clock));
        return QueryMapper.toQueryResponse(queryRepo.save(query));
    }

    @Override
    public void deleteQuery(UUID queryId, UserPrincipal currentUser) {
        Query query = queryRepo.findById(queryId).orElseThrow(() -> new IllegalArgumentException("Query not found"));
        if (!canAccess(query, currentUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to delete this query");
        }
        queryRepo.deleteById(queryId);
    }

    private boolean canAccess(Query query, UserPrincipal currentUser) {
        return query.getCreatedBy().equals(currentUser.getId()) || currentUser.getRole() == UserRole.ADMIN;
    }
}
