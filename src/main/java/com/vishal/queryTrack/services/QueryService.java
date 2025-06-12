package com.vishal.queryTrack.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.vishal.queryTrack.dto.GenericResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.vishal.queryTrack.dto.QueryRequest;
import com.vishal.queryTrack.dto.QueryResponse;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.repo.UserRepo;

@Service
public class QueryService {
    private QueryRepo queryRepo;
    private UserRepo userRepo;

    public QueryService(QueryRepo queryRepo, UserRepo userRepo) 
    {
        this.queryRepo = queryRepo;
        this.userRepo = userRepo;
    }
    
    public GenericResponse<Object> getQueries()
    {
        List<QueryResponse> queries;
        String role = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toArray()[0].toString();
        if(role.equals(UserRole.USER.toString()))
             queries =  fetchQueriesForUser();
        else
            queries = fetchQueriesForAdmin();

        return GenericResponse.builder()
            .data(queries)
            .build();
    
    }
        
    public GenericResponse<Object> addQuery(QueryRequest request)
    {
        String userEmailId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByEmailId(userEmailId)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Query query = new Query();
        query.setQueryIssueDate(LocalDateTime.now());
        query.setTitle(request.getQueryTitle());
        query.setDescription(request.getQueryDescription());
        query.setStatus(QueryStatus.OPEN);
        query.setUser(user);
        queryRepo.save(query);

        QueryResponse queryResponse = new QueryResponse();
        queryResponse.setQueryTitle(query.getTitle());
        queryResponse.setQueryDescription(query.getDescription());
        queryResponse.setQueryStatus(query.getStatus());
        queryResponse.setQueryDateTime(query.getQueryIssueDate());

        return GenericResponse.builder()
            .data(queryResponse)
            .message("Query Created Successfully")
            .build();
    }

    public GenericResponse<Object> updateQuery(QueryRequest request, Long queryId)
    {
        Query query = queryRepo.findById(queryId)
            .orElseThrow(() -> new IllegalArgumentException("Query not found"));

        String emailId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByEmailId(emailId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!query.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this query");
        }

        if (request.getQueryTitle() != null) query.setTitle(request.getQueryTitle());
        if (request.getQueryDescription() != null) query.setDescription(request.getQueryDescription());

        if (request.getQueryStatus() != null) {
            QueryStatus status = QueryStatus.valueOf(request.getQueryStatus().toUpperCase());
            query.setStatus(status);
        }

        queryRepo.save(query);

        QueryResponse queryResponse = new QueryResponse();
        queryResponse.setQueryTitle(query.getTitle());
        queryResponse.setQueryDescription(query.getDescription());
        queryResponse.setQueryStatus(query.getStatus());
        queryResponse.setQueryDateTime(query.getQueryIssueDate());

        return GenericResponse.builder()
            .data(queryResponse)
            .message("Query Updated Successfully")
            .build();
    }

    public GenericResponse<Object> deleteQuery(Long queryId)
    {
        Query query = queryRepo.findById(queryId)
            .orElseThrow(() -> new IllegalArgumentException("Query not found"));

        String emailId = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepo.findByEmailId(emailId).orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

        if(!query.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN)
        {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this query");
        }

        queryRepo.deleteById(queryId);

        return GenericResponse.builder()
            .message("Query Deleted Successfully")
            .build();
    }

    private List<QueryResponse> fetchQueriesForUser()
    {
        String emailId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByEmailId(emailId)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        List<Query> queries =  queryRepo.findByUser(user);

        return queries.stream()
                        .map(query -> new QueryResponse(
                            query.getId(),
                            query.getTitle(),
                            query.getDescription(),
                            query.getStatus(),
                            query.getQueryIssueDate(), null
                        ))
                        .collect(Collectors.toList());
    }

    private List<QueryResponse> fetchQueriesForAdmin()
    {
        List<Query> queries = queryRepo.findAll();
        return queries.stream()
                        .map(query -> new QueryResponse(
                            query.getId(),
                            query.getTitle(),
                            query.getDescription(),
                            query.getStatus(),
                            query.getQueryIssueDate(),
                            query.getUser().getEmailId()
                        ))
                        .collect(Collectors.toList());
    }

    
}
