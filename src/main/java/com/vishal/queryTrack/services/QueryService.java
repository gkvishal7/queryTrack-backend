package com.vishal.queryTrack.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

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
    
    public List<QueryResponse> getQueries() 
    {
        String role = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toArray()[0].toString();
        if(role.equals(UserRole.USER.toString()))
            return fetchQueriesForUser();
        else
            return fetchQueriesForAdmin();
    
    }
        
    public String addQuery(QueryRequest request) 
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

        return "Query added successfully";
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
