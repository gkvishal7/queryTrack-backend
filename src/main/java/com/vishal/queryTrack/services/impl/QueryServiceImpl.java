package com.vishal.queryTrack.services.impl;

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
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.QueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class QueryServiceImpl implements QueryService {
    private static final Logger logger = LoggerFactory.getLogger(QueryServiceImpl.class);
    private final QueryRepo queryRepo;
    private final UserRepo userRepo;
    private final CategoryRepo categoryRepo;

    public QueryServiceImpl(QueryRepo queryRepo, UserRepo userRepo, CategoryRepo categoryRepo) {
        this.queryRepo = queryRepo;
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
    }

    @Override
    public QuerySummaryResponse getQueries(int page, int size, UUID userId) {
        logger.info("Attempting to fetch queries with pagination. Page: {}, Size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryIssueDate"));

        User user = userRepo.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found in database for ID: {}", userId);
                    return new UsernameNotFoundException("User not found for ID: " + userId);
                });
        logger.debug("Fetching queries for user: {}", user.getEmailId());

        long openQueries = queryRepo.countByStatusAndUser(QueryStatus.OPEN, user);
        long inProgressQueries = queryRepo.countByStatusAndUser(QueryStatus.IN_PROGRESS, user);
        long closedQueries = queryRepo.countByStatusAndUser(QueryStatus.RESOLVED, user);
            
        Page<Query> queryPage =  queryRepo.findByUser(user, pageable);
        List<QuerySummary> queries = queryPage.getContent().stream()
                        .map(QueryMapper::toQuerySummary)
                        .collect(Collectors.toList());

        return QueryMapper.toQuerySummaryResponse(queries, new QueryStats(openQueries, inProgressQueries, closedQueries));
    }

    @Override
    public List<CategoryResponse> getCategories() {
        logger.info("Fetching categories summary with query counts.");
        List<Category> categories = categoryRepo.findAll(Sort.by(Sort.Direction.ASC, "name"));
        if (categories.isEmpty()) {
            logger.warn("No categories found in the database.");
            return List.of();
        }

        List<CategoryResponse> categoryResponses = categories.stream()
                .map(CategoryMapper::toCategoryResponse)
                .collect(Collectors.toList());

        return categoryResponses;
    }

    @Override
    public QueryResponse getQueryById(UUID queryId, UUID userId) {
        logger.info("Attempting to fetch query with ID: {}", queryId);

        User user = userRepo.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", userId);
                    return new UsernameNotFoundException("User not found");
                });
                            
        Query query = queryRepo.findById(queryId)
                .orElseThrow(() -> {
                    logger.warn("Query not found with ID: {}", queryId);
                    return new IllegalArgumentException("Query not found");
                });

        if (!user.getRole().equals(UserRole.ADMIN) && !query.getUser().getId().equals(user.getId()) ) {
            logger.warn("Unauthorized attempt to delete query ID: {} by user ID: {}", queryId, userId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to delete this query");
        }

        logger.info("Fetching query with Id {}", queryId);
        logger.info("Successfully fetched query with ID: {}", queryId);
        return QueryMapper.toQueryResponse(query);
                
    }

    @Override
    public QueryResponse addQuery(QueryRequest request, UUID userId) {
        logger.info("Attempting to add new query for user ID: {} with title: {}", userId, request.getTitle());
        User user = userRepo.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", userId);
                    return new UsernameNotFoundException("User not found");
                });

        Category category = categoryRepo.findByName(request.getCategoryName())
                .orElseThrow(() -> {
                    logger.warn("Category not found: {}", request.getCategoryName());
                    return new IllegalArgumentException("Category not found");
                });

        Query query = QueryMapper.toQuery(request, user, category);

        Query savedQuery = queryRepo.save(query);
        logger.info("Successfully added query with ID: {}", savedQuery.getId());

        return QueryMapper.toQueryResponse(savedQuery);
    }

    @Override
    public QueryResponse updateQuery(QueryRequest request, UUID queryId, UUID userId) {
        logger.info("Attempting to update query with ID: {} for user ID: {}", queryId, userId);
        Query query = queryRepo.findById(queryId)
                .orElseThrow(() -> {
                    logger.warn("Query not found with ID: {}", queryId);
                    return new IllegalArgumentException("Query not found");
                });

        User user = userRepo.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", userId);
                    return new UsernameNotFoundException("User not found");
                });

        if (!query.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            logger.warn("Unauthorized attempt to update query ID: {} by user ID: {}", queryId, userId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this query");
        }

       
        logger.debug("Updating query title from '{}' to '{}' for query ID: {}", query.getTitle(), request.getTitle(), queryId);
        query.setTitle(request.getTitle());
    
    
        logger.debug("Updating query description for query ID: {}", queryId);
        query.setDescription(request.getDescription());
        
        if(request.getStatus() != null){
            logger.debug("Updating query status from '{}' to '{}' for query ID: {}", query.getStatus(), request.getStatus(), queryId);
            query.setStatus(QueryStatus.valueOf(request.getStatus().toUpperCase()));
        }
    
        logger.debug("Updating query category from '{}' to '{}' for query ID: {}", query.getCategory(), request.getCategoryName(), queryId);
        Category category = categoryRepo.findByName(request.getCategoryName())
                .orElseThrow(() -> {
                    logger.warn("Category not found: {}", request.getCategoryName());
                    return new IllegalArgumentException("Category not found");
                });
        query.setCategory(category);

    
        logger.debug("Updating query priority from '{}' to '{}' for query ID: {}", query.getPriority(), request.getPriority(), queryId);
        query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));

        Query updatedQuery = queryRepo.save(query);
        logger.info("Successfully updated query with ID: {}", updatedQuery.getId());

        return QueryMapper.toQueryResponse(updatedQuery);
    }

    @Override
    public void deleteQuery(UUID queryId, UUID userId) {
        logger.info("Attempting to delete query with ID: {} for user ID: {}", queryId, userId);
        Query query = queryRepo.findById(queryId)
                .orElseThrow(() -> {
                    logger.warn("Query not found with ID: {}", queryId);
                    return new IllegalArgumentException("Query not found");
                });

        User user = userRepo.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", userId);
                    return new UsernameNotFoundException("User Not Found");
                });

        if (!query.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            logger.warn("Unauthorized attempt to delete query ID: {} by user ID: {}", queryId, userId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to delete this query");
        }

        queryRepo.deleteById(queryId);
        logger.info("Successfully deleted query with ID: {}", queryId);
    }
}


