package com.vishal.queryTrack.services;

import java.util.List;
import java.util.UUID;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.security.UserPrincipal;

public interface QueryService {
    QuerySummaryResponse getQueries(int page, int size, UserPrincipal currentUser);
    List<CategoryResponse> getCategories();
    QueryResponse getQueryById(UUID queryId, UserPrincipal currentUser);
    QueryResponse addQuery(QueryRequest request, UserPrincipal currentUser);
    QueryResponse updateQuery(QueryRequest request, UUID queryId, UserPrincipal currentUser);
    void deleteQuery(UUID queryId, UserPrincipal currentUser);
}
