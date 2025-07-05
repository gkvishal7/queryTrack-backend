package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.vishal.queryTrack.dto.QueryRequest;
import com.vishal.queryTrack.services.QueryService;

@RestController
@RequestMapping("/api")
public class QueryController {

    private static final Logger logger = LoggerFactory.getLogger(QueryController.class);
    private QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }
    
    @GetMapping("/queries")
    public ResponseEntity<GenericResponse<?>> getQueries() {
        logger.info("Get queries request received");
        GenericResponse<?> queryList = queryService.getQueries();
        logger.info("Queries retrieved successfully");
        return ResponseEntity.ok(queryList);
    }

    @PostMapping("/query")
    public ResponseEntity<GenericResponse<?>> addQuery(@Validated @RequestBody QueryRequest query) {
        logger.info("Add query request received with title: {}", query.getTitle());
        GenericResponse<?> savedQuery = queryService.addQuery(query);
        logger.info("Query added successfully with title: {}", query.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedQuery);
    }
    
    @PutMapping("/query/{queryId}")
    public ResponseEntity<GenericResponse<?>> updateQuery(@Validated @RequestBody QueryRequest query, @PathVariable Long queryId) {
        logger.info("Update query request received for queryId: {} with title: {}", queryId, query.getTitle());
        GenericResponse<?> updateQuery = queryService.updateQuery(query, queryId);
        logger.info("Query updated successfully for queryId: {}", queryId);
        return ResponseEntity.status(HttpStatus.CREATED).body(updateQuery);
    }

    @DeleteMapping("/query")
    public ResponseEntity<GenericResponse<?>> deleteQuery(@RequestParam Long queryId) {
        logger.info("Delete query request received for queryId: {}", queryId);
        GenericResponse<?> response = queryService.deleteQuery(queryId);
        logger.info("Query deleted successfully for queryId: {}", queryId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
