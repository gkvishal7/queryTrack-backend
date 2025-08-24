package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.QueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/queries")
public class QueryController {

    private static final Logger logger = LoggerFactory.getLogger(QueryController.class);
    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ResponseEntity<GenericResponse<QuerySummaryResponse >> getQueries(@RequestParam(defaultValue = "0") int page,
                                                                                  @RequestParam(defaultValue = "3") int size, @AuthenticationPrincipal UserPrincipal currentUser) {
        logger.info("Get queries request received with page: {} and size: {}", page, size);
        QuerySummaryResponse  querySummaryResponse = queryService.getQueries(page, size, currentUser.getId());
        logger.info("Queries retrieved successfully");
        GenericResponse<QuerySummaryResponse> genericResponse = new GenericResponse<>("Queries retrieved successfully", querySummaryResponse);
        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping("/categories")
    public ResponseEntity<GenericResponse<List<CategoryResponse>>> getCategories() {
        logger.info("Get categories summary request received");
        var categories = queryService.getCategories();
        logger.info("Categories summary retrieved successfully with {} categories.", categories.size());
        GenericResponse<List<CategoryResponse>> genericResponse = new GenericResponse<>("Categories summary retrieved successfully", categories);
        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping("/{queryId}")
    public ResponseEntity<GenericResponse<QueryResponse>> getQueryById(@PathVariable UUID queryId, @AuthenticationPrincipal UserPrincipal currentUser) {
        logger.info("Get query by id request received for queryId: {}", queryId);
        QueryResponse queryResponse = queryService.getQueryById(queryId, currentUser.getId());
        logger.info("Query retrieved successfully for queryId: {}", queryId);
        GenericResponse<QueryResponse> genericResponse = new GenericResponse<>("Query retrieved successfully", queryResponse);
        return ResponseEntity.ok(genericResponse);
    }

    @PostMapping
    public ResponseEntity<GenericResponse<QueryResponse>> addQuery(@Validated @RequestBody QueryRequest query, @AuthenticationPrincipal UserPrincipal currentUser) {
        logger.info("Add query request received with title: {}", query.getTitle());
        QueryResponse savedQuery = queryService.addQuery(query, currentUser.getId());
        logger.info("Query added successfully with title: {}", query.getTitle());
        GenericResponse<QueryResponse> genericResponse = new GenericResponse<>("Query created successfully", savedQuery);
        return ResponseEntity.status(HttpStatus.CREATED).body(genericResponse);
    }

    @PutMapping("/{queryId}")
    public ResponseEntity<GenericResponse<QueryResponse>> updateQuery(@Validated @RequestBody QueryRequest query, @PathVariable UUID queryId, @AuthenticationPrincipal UserPrincipal currentUser) {
        logger.info("Update query request received for queryId: {} with title: {}", queryId, query.getTitle());
        QueryResponse updatedQuery = queryService.updateQuery(query, queryId, currentUser.getId());
        logger.info("Query updated successfully for queryId: {}", queryId);
        GenericResponse<QueryResponse> genericResponse = new GenericResponse<>("Query updated successfully", updatedQuery);
        return ResponseEntity.ok(genericResponse);
    }

    @DeleteMapping("/{queryId}")
    public ResponseEntity<GenericResponse<String>> deleteQuery(@PathVariable UUID queryId, @AuthenticationPrincipal UserPrincipal currentUser) {
        logger.info("Delete query request received for queryId: {}", queryId);
        queryService.deleteQuery(queryId, currentUser.getId());
        logger.info("Query deleted successfully for queryId: {}", queryId);
        GenericResponse<String> genericResponse = new GenericResponse<>("Query deleted successfully", null);
        return ResponseEntity.ok(genericResponse);
    }
}
