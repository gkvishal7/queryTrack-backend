package com.vishal.queryTrack.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.vishal.queryTrack.dto.QueryRequest;
import com.vishal.queryTrack.dto.QueryResponse;
import com.vishal.queryTrack.services.QueryService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api")
public class QueryController {

    private QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }
    
    @GetMapping("/queries")
    public ResponseEntity<?> getQueries()
    {
         try {
            List<QueryResponse> queries = queryService.getQueries();
            return ResponseEntity.ok(queries);
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred"));
        }
    }

    @PostMapping("/query")
    public ResponseEntity<?> addQuery(@RequestBody QueryRequest query) 
    {   
        try {
            String response = queryService.addQuery(query);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Bad Input"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to add query"));
        }
    }
    
    @PutMapping("/query/{queryId}")
    public ResponseEntity<?> updateQuery(@RequestBody QueryRequest query, @PathVariable Long queryId) 
    {   
        try {
            String response = queryService.updateQuery(query, queryId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Bad Input"));
        } catch(ResponseStatusException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access Denied"));
        } catch (UsernameNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update query"));
        }
    }
}
