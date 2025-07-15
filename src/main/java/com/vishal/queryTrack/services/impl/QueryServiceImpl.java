package com.vishal.queryTrack.services.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.vishal.queryTrack.dto.GenericResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.vishal.queryTrack.dto.QueryRequest;
import com.vishal.queryTrack.dto.QueryResponse;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Category;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.QueryService;

@Service
public class QueryServiceImpl implements QueryService {
    private static final Logger logger = LoggerFactory.getLogger(QueryServiceImpl.class);
    private QueryRepo queryRepo;
    private UserRepo userRepo;

    public QueryServiceImpl(QueryRepo queryRepo, UserRepo userRepo) 
    {
        this.queryRepo = queryRepo;
        this.userRepo = userRepo;
    }
    
    public GenericResponse<Object> getQueries()
    {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("Getting queries for user: {}", userEmail);
        
        try {
            List<QueryResponse> queries;
            String role = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toArray()[0].toString();
            if(role.equals(UserRole.USER.toString())) {
                logger.debug("Fetching queries for USER role");
                queries = fetchQueriesForUser();
            } else {
                logger.debug("Fetching queries for ADMIN role");
                queries = fetchQueriesForAdmin();
            }

            logger.info("Retrieved {} queries for user: {}", queries.size(), userEmail);
            return GenericResponse.builder()
                .data(queries)
                .build();
        } catch (UsernameNotFoundException e) {
            logger.error("User not found in database for authenticated email: {}", userEmail, e);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found in database");
        } catch (Exception e) {
            logger.error("Error retrieving queries for user: {}", userEmail, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error retrieving queries");
        }
    }
        
    public GenericResponse<Object> addQuery(QueryRequest request)
    {
        String userEmailId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("Adding query for user: {} with title: {}", userEmailId, request.getTitle());
        
        User user = userRepo.findByEmailId(userEmailId)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        Query query = new Query();
        query.setQueryIssueDate(LocalDateTime.now());
        query.setTitle(request.getTitle());
        query.setDescription(request.getDescription());
        query.setCategory(Category.valueOf(request.getCategory().toUpperCase()));
        query.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
        query.setStatus(QueryStatus.OPEN);
        query.setUser(user);
        
        queryRepo.save(query);
        logger.debug("Query saved to database with ID: {}", query.getId());

        QueryResponse queryResponse = new QueryResponse();
        queryResponse.setTitle(query.getTitle());
        queryResponse.setDescription(query.getDescription());
        queryResponse.setStatus(query.getStatus());
        queryResponse.setCategory(query.getCategory());
        queryResponse.setPriority(query.getPriority());
        queryResponse.setDateTime(query.getQueryIssueDate());

        logger.info("Query created successfully with ID: {} for user: {}", query.getId(), userEmailId);
        return GenericResponse.builder()
            .data(queryResponse)
            .message("Query Created Successfully")
            .build();
    }

    public GenericResponse<Object> updateQuery(QueryRequest request, Long queryId)
    {
        String emailId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("Updating query with ID: {} by user: {}", queryId, emailId);
        
        Query query = queryRepo.findById(queryId)
            .orElseThrow(() -> new IllegalArgumentException("Query not found"));

        User user = userRepo.findByEmailId(emailId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!query.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            logger.warn("Unauthorized update attempt for query ID: {} by user: {}", queryId, emailId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this query");
        }

        if (request.getTitle() != null) {
            logger.debug("Updating query title to: {}", request.getTitle());
            query.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            logger.debug("Updating query description");
            query.setDescription(request.getDescription());
        }

        if (request.getStatus() != null) {
            QueryStatus status = QueryStatus.valueOf(request.getStatus().toUpperCase());
            logger.debug("Updating query status to: {}", status);
            query.setStatus(status);
        }

        if (request.getCategory() != null) {
            Category category = Category.valueOf(request.getCategory().toUpperCase());
            logger.debug("Updating query category to: {}", category);
            query.setCategory(category);
        }

        if (request.getPriority() != null) {
            Priority priority = Priority.valueOf(request.getPriority().toUpperCase());
            logger.debug("Updating query priority to: {}", priority);
            query.setPriority(priority);
        }

        queryRepo.save(query);
        logger.debug("Query updated and saved to database");

        QueryResponse queryResponse = new QueryResponse();
        queryResponse.setTitle(query.getTitle());
        queryResponse.setDescription(query.getDescription());
        queryResponse.setCategory(query.getCategory());
        queryResponse.setPriority(query.getPriority());
        queryResponse.setStatus(query.getStatus());
        queryResponse.setDateTime(query.getQueryIssueDate());

        logger.info("Query updated successfully with ID: {} by user: {}", queryId, emailId);
        return GenericResponse.builder()
            .data(queryResponse)
            .message("Query Updated Successfully")
            .build();
    }

    public GenericResponse<Object> deleteQuery(Long queryId)
    {
        String emailId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("Deleting query with ID: {} by user: {}", queryId, emailId);
        
        Query query = queryRepo.findById(queryId)
            .orElseThrow(() -> new IllegalArgumentException("Query not found"));

        User user = userRepo.findByEmailId(emailId).orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

        if(!query.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN)
        {
            logger.warn("Unauthorized delete attempt for query ID: {} by user: {}", queryId, emailId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this query");
        }

        queryRepo.deleteById(queryId);
        logger.debug("Query deleted from database with ID: {}", queryId);

        logger.info("Query deleted successfully with ID: {} by user: {}", queryId, emailId);
        return GenericResponse.builder()
            .message("Query Deleted Successfully")
            .build();
    }

    private List<QueryResponse> fetchQueriesForUser()
    {
        String emailId = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.debug("Fetching queries for user: {}", emailId);
        
        User user = userRepo.findByEmailId(emailId)
                            .orElseThrow(() -> {
                                logger.error("User not found in database for email: {}", emailId);
                                return new UsernameNotFoundException("User not found for email: " + emailId);
                            });
        List<Query> queries =  queryRepo.findByUser(user);

        logger.debug("Found {} queries for user: {}", queries.size(), emailId);
        return queries.stream()
                        .map(query -> {
                            QueryResponse response = new QueryResponse();
                            response.setQueryId(query.getId());
                            response.setTitle(query.getTitle());
                            response.setDescription(query.getDescription());
                            response.setStatus(query.getStatus());
                            response.setCategory(query.getCategory());
                            response.setPriority(query.getPriority());
                            response.setDateTime(query.getQueryIssueDate());
                            return response;
                        })
                        .collect(Collectors.toList());
    }

    private List<QueryResponse> fetchQueriesForAdmin()
    {
        logger.debug("Fetching all queries for admin");
        List<Query> queries = queryRepo.findAll();
        logger.debug("Found {} total queries for admin", queries.size());
        
        return queries.stream()
                        .map(query -> {
                            QueryResponse response = new QueryResponse();
                            response.setQueryId(query.getId());
                            response.setTitle(query.getTitle());
                            response.setDescription(query.getDescription());
                            response.setStatus(query.getStatus());
                            response.setCategory(query.getCategory());
                            response.setPriority(query.getPriority());
                            response.setDateTime(query.getQueryIssueDate());
                            response.setEmailId(query.getUser().getEmailId());
                            return response;
                        })
                        .collect(Collectors.toList());
    }

    
}
