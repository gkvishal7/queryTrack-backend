package com.vishal.queryTrack.services.impl;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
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
    public List<QuerySummaryResponse> getQueries() {
        logger.info("Attempting to fetch all queries.");
        List<QuerySummaryResponse> queries = queryRepo.findAll().stream()
                .map(QueryMapper::toQuerySummaryResponse)
                .collect(Collectors.toList());
        logger.info("Successfully fetched {} queries.", queries.size());
        return queries;
    }

    @Override
    public QueryResponse getQueryById(UUID queryId) {
        logger.info("Attempting to fetch query with ID: {}", queryId);
        Query query = queryRepo.findById(queryId)
                .orElseThrow(() -> {
                    logger.warn("Query not found with ID: {}", queryId);
                    return new IllegalArgumentException("Query not found");
                });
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

        Category category = categoryRepo.findByName(request.getCategory())
                .orElseThrow(() -> {
                    logger.warn("Category not found: {}", request.getCategory());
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

        if (request.getTitle() != null) {
            logger.debug("Updating query title from '{}' to '{}' for query ID: {}", query.getTitle(), request.getTitle(), queryId);
            query.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            logger.debug("Updating query description for query ID: {}", queryId);
            query.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            logger.debug("Updating query status from '{}' to '{}' for query ID: {}", query.getStatus(), request.getStatus(), queryId);
            query.setStatus(QueryStatus.valueOf(request.getStatus().toUpperCase()));
        }
        if (request.getCategory() != null) {
            logger.debug("Updating query category from '{}' to '{}' for query ID: {}", query.getCategory(), request.getCategory(), queryId);
            Category category = categoryRepo.findByName(request.getCategory())
                    .orElseThrow(() -> {
                        logger.warn("Category not found: {}", request.getCategory());
                        return new IllegalArgumentException("Category not found");
                    });
            query.setCategory(category);
        }
        if (request.getPriority() != null) {
            logger.debug("Updating query priority from '{}' to '{}' for query ID: {}", query.getPriority(), request.getPriority(), queryId);
            query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        }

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


