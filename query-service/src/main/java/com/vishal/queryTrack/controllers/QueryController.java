package com.vishal.queryTrack.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vishal.queryTrack.dto.ApiResponse;
import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.QueryService;

@RestController
@RequestMapping("/api/v1/queries")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<QuerySummaryResponse>> getQueries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(new ApiResponse<>("Queries retrieved successfully", queryService.getQueries(page, size, currentUser)));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        return ResponseEntity.ok(new ApiResponse<>("Categories summary retrieved successfully", queryService.getCategories()));
    }

    @GetMapping("/{queryId}")
    public ResponseEntity<ApiResponse<QueryResponse>> getQueryById(@PathVariable UUID queryId,
                                                                       @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(new ApiResponse<>("Query retrieved successfully", queryService.getQueryById(queryId, currentUser)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<QueryResponse>> addQuery(@Validated @RequestBody QueryRequest query,
                                                                   @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Query created successfully", queryService.addQuery(query, currentUser)));
    }

    @PutMapping("/{queryId}")
    public ResponseEntity<ApiResponse<QueryResponse>> updateQuery(@Validated @RequestBody QueryRequest query,
                                                                      @PathVariable UUID queryId,
                                                                      @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(new ApiResponse<>("Query updated successfully", queryService.updateQuery(query, queryId, currentUser)));
    }

    @DeleteMapping("/{queryId}")
    public ResponseEntity<ApiResponse<String>> deleteQuery(@PathVariable UUID queryId,
                                                               @AuthenticationPrincipal UserPrincipal currentUser) {
        queryService.deleteQuery(queryId, currentUser);
        return ResponseEntity.ok(new ApiResponse<>("Query deleted successfully", null));
    }
}
