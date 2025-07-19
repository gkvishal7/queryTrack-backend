package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;

import java.util.List;
import java.util.UUID;

public interface QueryService {
    List<QuerySummaryResponse> getQueries();
    QueryResponse getQueryById(UUID queryId);
    QueryResponse addQuery(QueryRequest request, UUID userId);
    QueryResponse updateQuery(QueryRequest request, UUID queryId, UUID userId);
    void deleteQuery(UUID queryId, UUID userId);
}
