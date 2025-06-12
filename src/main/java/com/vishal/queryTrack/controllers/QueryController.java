package com.vishal.queryTrack.controllers;

import com.vishal.queryTrack.dto.GenericResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.vishal.queryTrack.dto.QueryRequest;
import com.vishal.queryTrack.services.QueryService;

@RestController
@RequestMapping("/api")
public class QueryController {

    private QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }
    
    @GetMapping("/queries")
    public ResponseEntity<GenericResponse<?>> getQueries() {
        GenericResponse<?> queryList = queryService.getQueries();
        return ResponseEntity.ok(queryList);
    }

    @PostMapping("/query")
    public ResponseEntity<GenericResponse<?>> addQuery(@Validated @RequestBody QueryRequest query) {
        GenericResponse<?> savedQuery = queryService.addQuery(query);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedQuery);
    }
    
    @PutMapping("/query/{queryId}")
    public ResponseEntity<GenericResponse<?>> updateQuery(@Validated @RequestBody QueryRequest query, @PathVariable Long queryId) {
        GenericResponse<?> updateQuery = queryService.updateQuery(query, queryId);
        return ResponseEntity.status(HttpStatus.CREATED).body(updateQuery);
    }

    @DeleteMapping("/query")
    public ResponseEntity<GenericResponse<?>> deleteQuery(@RequestParam Long queryId) {
        GenericResponse<?> response = queryService.deleteQuery(queryId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
